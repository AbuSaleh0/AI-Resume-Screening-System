package com.resumescreener.parser;

import com.resumescreener.model.Candidate;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ResumeParser reads .txt resume files and extracts candidate information.
 * Extracts: name, full text, skills, education, and experience.
 */
public class ResumeParser {

    /**
     * A built-in list of known technical skills to match against.
     * This acts as our "skills dictionary" for extraction.
     */
    private static final List<String> KNOWN_SKILLS = Arrays.asList(
        "java", "python", "javascript", "typescript", "c++", "c#", "ruby", "go", "swift", "kotlin",
        "html", "css", "react", "angular", "vue", "node.js", "spring boot", "spring", "django",
        "flask", "express", "sql", "mysql", "postgresql", "mongodb", "sqlite", "oracle",
        "docker", "kubernetes", "aws", "azure", "gcp", "git", "github", "linux", "windows",
        "rest api", "graphql", "microservices", "agile", "scrum", "jira", "jenkins", "ci/cd",
        "machine learning", "deep learning", "data structures", "algorithms", "oop",
        "figma", "ui/ux design", "photoshop", "illustrator",
        "excel", "power bi", "tableau", "data analysis", "statistics",
        "communication", "teamwork", "leadership", "problem solving"
    );

    /**
     * Parses a .txt resume file and returns a Candidate object.
     *
     * @param file the .txt resume file
     * @return a Candidate object with extracted information
     * @throws IOException if the file cannot be read
     */
    public Candidate parseFile(File file) throws IOException {
        // Step 1: Read the entire file content
        String fullText = readFile(file);

        // Step 2: Extract the candidate's name (first non-empty line)
        String name = extractName(fullText);

        // Step 3: Create candidate object
        Candidate candidate = new Candidate(name, fullText);

        // Step 4: Extract skills by matching against known skills list
        candidate.setSkills(extractSkills(fullText));

        // Step 5: Extract education info
        candidate.setEducation(extractEducation(fullText));

        // Step 6: Extract experience info
        candidate.setExperience(extractExperience(fullText));

        return candidate;
    }

    /**
     * Reads the entire content of a text file.
     */
    private String readFile(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * Extracts the candidate's name from the resume text.
     * Heuristic: the first non-empty line is assumed to be the name.
     */
    private String extractName(String text) {
        String[] lines = text.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                return trimmed;
            }
        }
        return "Unknown";
    }

    /**
     * Extracts skills from the resume text by matching against
     * our known skills dictionary. Case-insensitive matching.
     */
    private List<String> extractSkills(String text) {
        List<String> found = new ArrayList<>();
        String lowerText = text.toLowerCase();

        for (String skill : KNOWN_SKILLS) {
            if (lowerText.contains(skill.toLowerCase())) {
                found.add(skill);
            }
        }
        return found;
    }

    /**
     * Extracts education information from the resume.
     * Looks for common degree keywords.
     */
    private String extractEducation(String text) {
        String[] degreeKeywords = {
            "bachelor", "master", "phd", "b.sc", "m.sc", "b.tech", "m.tech",
            "b.e", "m.e", "mba", "diploma", "associate degree",
            "computer science", "software engineering", "information technology"
        };

        StringBuilder education = new StringBuilder();
        String lowerText = text.toLowerCase();

        for (String keyword : degreeKeywords) {
            if (lowerText.contains(keyword)) {
                // Find the line containing this keyword
                for (String line : text.split("\n")) {
                    if (line.toLowerCase().contains(keyword) && !education.toString().contains(line.trim())) {
                        if (education.length() > 0) education.append("; ");
                        education.append(line.trim());
                    }
                }
            }
        }
        return education.length() > 0 ? education.toString() : "Not specified";
    }

    /**
     * Extracts experience information from the resume.
     * Looks for year ranges like "2020 - 2023" to estimate experience.
     */
    private String extractExperience(String text) {
        List<String> experienceLines = new ArrayList<>();
        boolean inExperience = false;

        for (String line : text.split("\n")) {
            String trimmed = line.trim();
            String upper = trimmed.toUpperCase();

            // Start capturing when we find an EXPERIENCE section
            if (upper.startsWith("EXPERIENCE") || upper.startsWith("WORK EXPERIENCE")) {
                inExperience = true;
                continue;
            }

            // Stop capturing when we hit another section header
            if (inExperience && (upper.startsWith("CERTIFICATION") || upper.startsWith("SKILLS")
                    || upper.startsWith("EDUCATION") || upper.startsWith("OBJECTIVE")
                    || upper.startsWith("PROJECT"))) {
                break;
            }

            // Capture experience lines (job titles with companies)
            if (inExperience && !trimmed.isEmpty() && !trimmed.startsWith("-")) {
                experienceLines.add(trimmed);
            }
        }

        return experienceLines.isEmpty() ? "Not specified" : String.join("; ", experienceLines);
    }
}
