package com.resumescreener.engine;

import com.resumescreener.model.Candidate;

import java.util.*;

/**
 * Matcher combines keyword matching, scoring, and ranking into a single class.
 *
 * How it works:
 * 1. Tokenizes the job description into keywords (removing stop words)
 * 2. For each candidate, checks how many job keywords appear in their resume
 * 3. Score = (matched keywords / total job keywords) * 100
 * 4. Ranks candidates by score (highest first)
 */
public class Matcher {

    /**
     * Common English stop words to filter out from job descriptions.
     * These words don't carry useful meaning for matching.
     */
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "an", "the", "is", "are", "was", "were", "be", "been", "being",
        "have", "has", "had", "do", "does", "did", "will", "would", "could",
        "should", "may", "might", "shall", "can", "need", "must",
        "and", "or", "but", "nor", "not", "so", "yet", "both", "either", "neither",
        "in", "on", "at", "to", "for", "of", "with", "by", "from", "as",
        "into", "through", "during", "before", "after", "above", "below",
        "between", "under", "over", "about", "against", "along",
        "i", "me", "my", "we", "our", "you", "your", "he", "she", "it",
        "they", "them", "their", "this", "that", "these", "those",
        "what", "which", "who", "whom", "when", "where", "why", "how",
        "if", "then", "else", "all", "each", "every", "any", "few", "more",
        "most", "some", "such", "no", "only", "own", "same", "than", "too",
        "very", "just", "also", "now", "here", "there", "up", "out",
        "well", "back", "even", "still", "new", "old", "first", "last",
        "long", "great", "little", "right", "good", "best", "better",
        "looking", "seeking", "required", "preferred", "experience",
        "role", "position", "work", "working", "using", "used", "able",
        "including", "like", "etc", "years", "year", "strong", "knowledge"
    ));

    /**
     * Matches a list of candidates against a job description.
     * Returns the list sorted by score (highest first).
     *
     * @param jobDescription the job description text
     * @param candidates     list of candidates to evaluate
     * @return sorted list of candidates with scores and matched keywords set
     */
    public List<Candidate> matchAndRank(String jobDescription, List<Candidate> candidates) {
        // Step 1: Extract meaningful keywords from the job description
        List<String> jobKeywords = extractKeywords(jobDescription);

        System.out.println("[Matcher] Job keywords extracted: " + jobKeywords);
        System.out.println("[Matcher] Total job keywords: " + jobKeywords.size());

        // Step 2: Score each candidate
        for (Candidate candidate : candidates) {
            scoreCandidate(candidate, jobKeywords);
        }

        // Step 3: Sort by score descending (highest score first)
        candidates.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        return candidates;
    }

    /**
     * Extracts meaningful keywords from text.
     * Process: lowercase → split into words → remove stop words → remove duplicates.
     */
    public List<String> extractKeywords(String text) {
        // Convert to lowercase
        String lower = text.toLowerCase();

        // Split on non-alphanumeric characters (keep words only)
        String[] tokens = lower.split("[^a-zA-Z0-9+#]+");

        // Filter out stop words and short tokens, remove duplicates
        Set<String> keywords = new LinkedHashSet<>();
        for (String token : tokens) {
            String trimmed = token.trim();
            if (trimmed.length() > 1 && !STOP_WORDS.contains(trimmed)) {
                keywords.add(trimmed);
            }
        }

        return new ArrayList<>(keywords);
    }

    /**
     * Scores a single candidate against the job keywords.
     * Score = (number of matched keywords / total job keywords) * 100
     */
    private void scoreCandidate(Candidate candidate, List<String> jobKeywords) {
        String resumeLower = candidate.getResumeText().toLowerCase();
        List<String> matched = new ArrayList<>();

        // Check which job keywords appear in the resume text
        for (String keyword : jobKeywords) {
            if (resumeLower.contains(keyword)) {
                matched.add(keyword);
            }
        }

        // Calculate score as a percentage
        double score = 0.0;
        if (!jobKeywords.isEmpty()) {
            score = ((double) matched.size() / jobKeywords.size()) * 100.0;
        }

        // Round to 2 decimal places
        score = Math.round(score * 100.0) / 100.0;

        candidate.setScore(score);
        candidate.setMatchedKeywords(matched);

        System.out.println("[Matcher] " + candidate.getName()
                + " → Score: " + score + "% | Matched: " + matched);
    }

    /**
     * Generates a human-readable explanation of the matching score.
     *
     * @param candidate the candidate with score already calculated
     * @param totalJobKeywords total number of keywords in the job description
     * @return a string explaining the score
     */
    public String explainScore(Candidate candidate, int totalJobKeywords) {
        StringBuilder explanation = new StringBuilder();
        explanation.append("Candidate: ").append(candidate.getName()).append("\n");
        explanation.append("Score: ").append(candidate.getScore()).append("%\n");
        explanation.append("Matched ").append(candidate.getMatchedKeywords().size())
                   .append(" out of ").append(totalJobKeywords).append(" job keywords.\n");
        explanation.append("Matched Keywords: ").append(
                String.join(", ", candidate.getMatchedKeywords()));
        return explanation.toString();
    }
}
