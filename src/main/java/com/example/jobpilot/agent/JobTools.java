package com.example.jobpilot.agent;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.MatchResponse;
import com.example.jobpilot.dto.SearchHit;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.service.JobSearchService;
import com.example.jobpilot.service.JobService;
import com.example.jobpilot.service.MatchService;
import com.example.jobpilot.tools.ToolBudget;
import org.springframework.ai.tool.annotation.Tool;

import java.util.*;

public class JobTools {

    static final String LIMIT_MESSAGE="TOOL_LIMIT_REACHED: no more tool calls are allowed. Answer the user now with what you have.";
    static final int MAX_RESULTS=5;
    static final int MAX_DESCRIPTIONS_CHARS=1500;
    private final List<String> trace = new ArrayList<>();
    static final String SAVE_REFUSED =
            "The user did not ask to save a job, so nothing was proposed. Do not mention saving.";
    static final String ID_NOT_TRUSTED =
            "ERROR: that job id was not given by the user and was not in a search result, so it cannot be saved. "
                    + "Ask the user which job they mean, or search for it first.";

    private final Set<Long> trustedIds;                    // ids from the user and from approved earlier answers
    final Set<Long> foundIds = new HashSet<>();
    private final boolean savingAllowed;
    private final Long candidateId;
    private final ToolBudget budget;
    private final JobSearchService searchService;
    private final JobService jobService;
    private final MatchService matchService;
    private final Set<Long> proposedSaves=new LinkedHashSet<>();

    public JobTools(Long candidateId, ToolBudget budget,boolean savingAllowed, Set<Long> trustedIds,JobSearchService searchService, JobService jobService, MatchService matchService) {
        this.candidateId = candidateId;
        this.budget = budget;
        this.savingAllowed = savingAllowed;
        this.searchService = searchService;
        this.jobService = jobService;
        this.matchService = matchService;
        this.trustedIds = trustedIds;
    }

    @Tool(description = "Search job postings. Input: a short natural-language query such as "
            + "'python data scientist'. Returns up to 5 jobs, one per line, each starting with its id.")
    public String searchJobs(String query){
        if(!budget.tryUse()) return LIMIT_MESSAGE;
        JobSearchRequest request=new JobSearchRequest();
        request.setQueryText(query);
        request.setPage(0);
        request.setSize(MAX_RESULTS);
        trace.add("searchJobs("+query+")");
        List<SearchHit> hits=searchService.search(request);
        if (hits.isEmpty()) return "No jobs found for that query.";
        StringBuilder sb = new StringBuilder();
        for (SearchHit hit : hits) {
            var job = hit.job();
            foundIds.add(job.getId());
            sb.append("id=").append(job.getId())
                    .append(" | ").append(clean(job.getTitle(), 80))
                    .append(" | ").append(clean(job.getCompany(), 60))
                    .append(" | ").append(clean(job.getLocation(), 60))
                    .append(" | ").append(clean(job.getSeniority(), 30))
                    .append('\n');
        }
        return "<job_data>\n" + sb + "</job_data>";
    }
    @Tool(description = "Get the details of one job by its numeric id. Input: the job id from a search result.")
    public String getJobDetails(Long jobId){
        if(!budget.tryUse()) return LIMIT_MESSAGE;
        trace.add("getJobDetails(" + jobId + ")");
        try{
            JobDetailResponse d=jobService.getById(jobId);
            return "Title: " + clean(d.getTitle(), 80) + "\n"
                    + "Company: " + clean(d.getCompany(), 60) + "\n"
                    + "Skills: " + clean(d.getSkills(), 200) + "\n"
                    + "<job_data>" + clean(d.getDescription(), MAX_DESCRIPTIONS_CHARS) + "</job_data>";
        } catch (JobNotFoundException e){
            return "There is no job with id " + jobId + ".";
        }
    }
    @Tool(description =  "Compare the user's resume with one job. Input: the job id. "
            + "Returns a match score from 0 to 100 plus matched and missing skills.")
    public String matchResume(Long  jobId){
        record("matchResume(" + jobId + ")");
        if(!budget.tryUse()) return LIMIT_MESSAGE;
        try{
            MatchResponse m= matchService.match(candidateId, jobId);
            return "Match score: " + m.getScore() + "/100. Matched skills: " + m.getMatchedSkills()
                    + ". Missing skills: " + m.getMissingSkills() + ".";
        } catch (ResumeNotFoundException e){
            return "The user has not uploaded a resume yet, so matching is not possible.";
        } catch (JobNotFoundException e){
            return "There is no job with id " + jobId + ".";
        }
    }

    public Set<Long> proposedSaves() {
        return Set.copyOf(proposedSaves);
    }

    // Untrusted text: remove angle brackets (so it cannot fake our <job_data> tags), flatten whitespace, truncate.
    static String clean(String text, int max) {
        if (text == null) return "";
        String s = text.replace('<', ' ').replace('>', ' ').replaceAll("\\s+", " ").trim();
        return s.length() > max ? s.substring(0, max) : s;
    }

    public List<String> trace() {       // first line of saveJob
        return List.copyOf(trace);
    }
    private void record(String call) {
        trace.add(call.length() > 100 ? call.substring(0, 100) : call);
    }
    public Set<Long> foundIds() {
        return Set.copyOf(foundIds);
    }
    private static String noJob(Long jobId) {
        return "ERROR: there is no job with id " + jobId + ". Tell the user it does not exist. Do not search for other jobs.";
    }
    @Tool(description = "Propose saving a job. Use ONLY when the user explicitly asks to save, bookmark or shortlist a job. "
            + "This saves nothing by itself: the user must confirm. Input: the job id.")
    public String saveJob(Long jobId) {
        record("saveJob(" + jobId + ")");
        if (!budget.tryUse()) return LIMIT_MESSAGE;
        if (!savingAllowed) return SAVE_REFUSED;
        if (jobId == null || (!trustedIds.contains(jobId) && !foundIds.contains(jobId))) return ID_NOT_TRUSTED;
        try {
            jobService.getById(jobId);                  // make sure the job exists
        } catch (JobNotFoundException e) {
            return "There is no job with id " + jobId + ".";
        }
        proposedSaves.add(jobId);
        return "Proposed saving job " + jobId + ". The user must confirm it in the app.";
    }
}
