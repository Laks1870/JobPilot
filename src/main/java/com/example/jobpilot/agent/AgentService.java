package com.example.jobpilot.agent;

import com.example.jobpilot.dto.AgentResponse;
import com.example.jobpilot.service.CandidateService;
import com.example.jobpilot.service.JobSearchService;
import com.example.jobpilot.service.JobService;
import com.example.jobpilot.service.MatchService;
import com.example.jobpilot.tools.ToolBudget;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AgentService {
    private static final Logger log = LoggerFactory.getLogger(AgentService.class);
    static final int MAX_TOOL_CALLS = 6;
    static final int MAX_HISTORY_CHARS = 500;
    static final String FALLBACK = "Sorry, I could not complete that request. Please try again.";
    private static final java.util.regex.Pattern SAVE_INTENT =
            java.util.regex.Pattern.compile("\\b(save|saving|bookmark|shortlist|favou?rite)\\b",
                    java.util.regex.Pattern.CASE_INSENSITIVE);
    static final String UNSAFE_ANSWER = "I could not give a reliable answer to that. Please rephrase your request.";
    private final AgentModel model;
    private final ConversationMemory memory;
    private final CandidateService candidateService;
    private final JobSearchService searchService;
    private final JobService jobService;
    private final MatchService matchService;

    public AgentService(AgentModel model, ConversationMemory memory, CandidateService candidateService,
                        JobSearchService searchService, JobService jobService, MatchService matchService) {
        this.model = model;
        this.memory = memory;
        this.candidateService = candidateService;
        this.searchService = searchService;
        this.jobService = jobService;
        this.matchService = matchService;
    }
    public AgentResponse chat(Long candidateId, String message, String conversationId) {
        candidateService.getById(candidateId);               // 404 for an unknown candidate

        String convId = (conversationId == null || conversationId.isBlank()) ? "default" : conversationId.trim();
        String key = candidateId + ":" + convId;

        List<ConversationMemory.Turn> history = memory.recent(key);
        Set<Long> trusted = trustedIds(history, message);
        ToolBudget budget = new ToolBudget(MAX_TOOL_CALLS);
        JobTools tools = new JobTools(candidateId, budget, userAskedToSave(message), trusted,
                searchService, jobService, matchService);

        String answer;
        try {
            answer = model.answer(buildUserPrompt(history, message), tools);
            List<String> problems = problems(answer, trusted, tools);
            if (!problems.isEmpty()) {
                log.warn("Agent answer rejected for candidate {}: {}", candidateId, problems);
                answer = model.answer(correctedPrompt(history, message, problems), tools);
                if (answer == null || answer.isBlank()) {
                    return new AgentResponse(FALLBACK, List.of(), budget.used(), tools.trace());
                }
                if (!problems(answer, trusted, tools).isEmpty()) {
                    return new AgentResponse(UNSAFE_ANSWER, List.of(), budget.used(), tools.trace());
                }
            }
        } catch (RuntimeException e) {
            log.warn("Agent call failed for candidate {}: {}", candidateId, e.getMessage());
            return new AgentResponse(FALLBACK, List.of(), budget.used(), tools.trace());
        }

        if (answer == null || answer.isBlank()) {
            return new AgentResponse(FALLBACK, List.of(), budget.used(), tools.trace());
        }
        memory.append(key, new ConversationMemory.Turn(message, answer));       // only approved answers are remembered
        List<Long> proposed = tools.proposedSaves().stream().sorted().toList();
        return new AgentResponse(answer, proposed, budget.used(), tools.trace());
    }

    // ids the user typed, plus ids in earlier answers (those already passed the guard)
    static Set<Long> trustedIds(List<ConversationMemory.Turn> history, String message) {
        Set<Long> ids = new HashSet<>(AnswerGuard.numbersIn(message));
        for (ConversationMemory.Turn t : history) {
            ids.addAll(AnswerGuard.numbersIn(t.user()));
            ids.addAll(AnswerGuard.jobIdsIn(t.assistant()));
        }
        return ids;
    }

    private static List<String> problems(String answer, Set<Long> trusted, JobTools tools) {
        Set<Long> allowed = new HashSet<>(trusted);
        allowed.addAll(tools.foundIds());
        return AnswerGuard.problems(answer, allowed);
    }

    static String correctedPrompt(List<ConversationMemory.Turn> history, String message, List<String> problems) {
        return buildUserPrompt(history, message)
                + "\n\nYour previous answer was rejected because " + String.join("; ", problems)
                + ". Answer again using only what the tools returned. Do not mention tool names, tags or job ids you were not given.";
    }

    static String buildUserPrompt(List<ConversationMemory.Turn> history, String message) {
        StringBuilder sb = new StringBuilder();
        if (!history.isEmpty()) {
            sb.append("Conversation so far:\n");
            for (ConversationMemory.Turn t : history) {
                sb.append("User: ").append(shorten(t.user())).append('\n')
                        .append("Assistant: ").append(shorten(t.assistant())).append('\n');
            }
            sb.append('\n');
        }
        sb.append("New message from the user:\n").append(message.trim());
        return sb.toString();
    }

    private static String shorten(String s) {
        return s.length() > MAX_HISTORY_CHARS ? s.substring(0, MAX_HISTORY_CHARS) + "..." : s;
    }
    static boolean userAskedToSave(String message) {
        return message != null && SAVE_INTENT.matcher(message).find();
    }
}
