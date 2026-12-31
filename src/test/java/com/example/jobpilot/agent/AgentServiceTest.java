package com.example.jobpilot.agent;

import com.example.jobpilot.dto.*;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.service.CandidateService;
import com.example.jobpilot.service.JobSearchService;
import com.example.jobpilot.service.JobService;
import com.example.jobpilot.service.MatchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {

    @Mock
    AgentModel model;
    @Mock
    CandidateService candidateService;
    @Mock
    JobSearchService searchService;
    @Mock
    JobService jobService;
    @Mock
    MatchService matchService;
    ConversationMemory memory = new InMemoryConversationMemory();
    AgentService service;

    @BeforeEach
    void setUp() {
        service = new AgentService(model, memory, candidateService, searchService, jobService, matchService);
    }

    @Test
    void returnsModelAnswerAndRemembersTheTurn() {
        when(model.answer(any(), any())).thenReturn("Here are 2 jobs.");

        AgentResponse res = service.chat(1L, "find me jobs", "c1");

        assertEquals("Here are 2 jobs.", res.answer());
        assertEquals(1, memory.recent("1:c1").size());
    }

    @Test void secondMessageIncludesHistoryInThePrompt() {
        when(model.answer(any(), any())).thenReturn("first answer", "second answer");

        service.chat(1L, "find data jobs", "c1");
        service.chat(1L, "which one fits me?", "c1");

        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(model, times(2)).answer(prompt.capture(), any());
        assertTrue(prompt.getAllValues().get(1).contains("User: find data jobs"));
        assertTrue(prompt.getAllValues().get(1).contains("Assistant: first answer"));
    }

    @Test void conversationsOfDifferentCandidatesAreIsolated() {
        when(model.answer(any(), any())).thenReturn("answer");

        service.chat(1L, "my secret question", "shared");
        service.chat(2L, "hello", "shared");

        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(model, times(2)).answer(prompt.capture(), any());
        assertFalse(prompt.getAllValues().get(1).contains("my secret question"));
    }

    @Test void toolsAreBoundToTheRequestingCandidate() {
        MatchResponse m = new MatchResponse();
        m.setScore(40);
        when(matchService.match(5L, 9L)).thenReturn(m);
        when(model.answer(any(), any())).thenAnswer(inv -> {
            JobTools tools = inv.getArgument(1);
            tools.matchResume(9L);                           // the model supplies only the job id
            return "done";
        });

        service.chat(5L, "match job 9", null);

        verify(matchService).match(5L, 9L);
    }

    @Test void proposedSavesAreReturnedButNothingIsSaved() {
        when(jobService.getById(7L)).thenReturn(new JobDetailResponse());
        when(model.answer(any(), any())).thenAnswer(inv -> {
            ((JobTools) inv.getArgument(1)).saveJob(7L);
            return "I suggest saving job 7.";
        });

        AgentResponse res = service.chat(1L, "save job 7", "c1");

        assertEquals(List.of(7L), res.proposedSaves());
    }

    @Test void modelFailureGivesFallbackAndIsNotRemembered() {
        when(model.answer(any(), any())).thenThrow(new RuntimeException("ollama down"));

        AgentResponse res = service.chat(1L, "hi", "c1");

        assertEquals(AgentService.FALLBACK, res.answer());
        assertTrue(memory.recent("1:c1").isEmpty());
    }

    @Test void blankAnswerGivesFallback() {
        when(model.answer(any(), any())).thenReturn("   ");
        assertEquals(AgentService.FALLBACK, service.chat(1L, "hi", "c1").answer());
    }

    @Test void unknownCandidateNeverReachesTheModel() {
        when(candidateService.getById(99L)).thenThrow(new CandidateNotFoundException(99L));

        assertThrows(CandidateNotFoundException.class, () -> service.chat(99L, "hi", "c1"));
        verify(model, never()).answer(any(), any());
    }
    @Test void answerWithAnIdNobodyProvidedIsRetriedThenReplaced() {
        when(model.answer(any(), any())).thenReturn("Call saveJob with id 1.", "Job id 1 is the best.");

        AgentResponse res = service.chat(1L, "tell me about my options", "c1");

        assertTrue(res.answer().startsWith("I could not give a reliable answer"));
        verify(model, times(2)).answer(any(), any());
        assertTrue(memory.recent("1:c1").isEmpty());
    }

    @Test void badFirstAnswerIsRetriedAndTheGoodSecondOneIsUsed() {
        when(model.answer(any(), any())).thenReturn("I will call saveJob(1).", "Here are your results.");

        assertEquals("Here are your results.", service.chat(1L, "hi", "c1").answer());
    }

    @Test void idsFromEarlierApprovedAnswersAreTrusted() {
        when(searchService.search(any())).thenReturn(List.of(hit(4518L)));
        when(model.answer(any(), any()))
                .thenAnswer(inv -> { ((JobTools) inv.getArgument(1)).searchJobs("x"); return "Job ID: 4518, Data Scientist"; })
                .thenReturn("Job 4518 asks for Python.");

        service.chat(1L, "find jobs", "c1");
        AgentResponse res = service.chat(1L, "tell me more about the first one", "c1");

        assertEquals("Job 4518 asks for Python.", res.answer());
        verify(model, times(2)).answer(any(), any());        // no retry was needed
    }

    private SearchHit hit(long id) {
        JobSummaryResponse j = new JobSummaryResponse();
        j.setId(id);
        j.setTitle("Data Scientist");
        j.setCompany("Acme");
        return new SearchHit(j, 0.5);
    }

    @Test void trustedIdsCombineUserMessagesAndApprovedAnswers() {
        List<ConversationMemory.Turn> history = List.of(new ConversationMemory.Turn("show job 12", "Job ID: 34 looks good"));
        assertEquals(Set.of(12L, 34L, 56L), AgentService.trustedIds(history, "save 56"));
    }
}
