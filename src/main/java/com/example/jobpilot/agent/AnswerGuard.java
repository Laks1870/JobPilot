package com.example.jobpilot.agent;

    import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

    // Pure checks on a text. No Spring, no database.
    public final class AnswerGuard{

        private static final Pattern INTERNAL = Pattern.compile(
                "\\b(saveJob|searchJobs|getJobDetails|matchResume)\\b|job_data", Pattern.CASE_INSENSITIVE);

        // "job 12", "Job ID: 12", "id `12`", "ID 12"
        private static final Pattern JOB_ID = Pattern.compile(
                "\\b(?:job(?:\\s+id)?|id)\\s*[:=#`*\"']*\\s*(\\d{1,9})\\b", Pattern.CASE_INSENSITIVE);

        private static final Pattern NUMBER = Pattern.compile("\\b\\d{1,9}\\b");

        private AnswerGuard() {}

        public static Set<Long> jobIdsIn(String text) {
            Set<Long> ids = new LinkedHashSet<>();
            if (text == null) return ids;
            Matcher m = JOB_ID.matcher(text);
            while (m.find()) ids.add(Long.parseLong(m.group(1)));
            return ids;
        }

        public static Set<Long> numbersIn(String text) {
            Set<Long> ids = new LinkedHashSet<>();
            if (text == null) return ids;
            Matcher m = NUMBER.matcher(text);
            while (m.find()) ids.add(Long.parseLong(m.group()));
            return ids;
        }

        // Reasons to reject an answer. Empty list = the answer may be shown.
        public static List<String> problems(String answer, Set<Long> allowedIds) {
            List<String> out = new ArrayList<>();
            if (answer == null || answer.isBlank()) return out;
            if (INTERNAL.matcher(answer).find()) {
                out.add("it mentions an internal tool or tag name");
            }
            for (Long id : jobIdsIn(answer)) {
                if (!allowedIds.contains(id)) {
                    out.add("it mentions job id " + id + ", which the user did not give and no search returned");
                }
            }
            return out;
        }
}
