package com.resumescreener.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Candidate model class.
 * Stores candidate information extracted from a resume file.
 */
public class Candidate {

    private int id;
    private String name;
    private String resumeText;
    private List<String> skills;
    private String education;
    private String experience;

    // --- Fields set after matching ---
    private double score;
    private List<String> matchedKeywords;

    /**
     * Constructor for creating a new Candidate from parsed resume.
     */
    public Candidate(String name, String resumeText) {
        this.name = name;
        this.resumeText = resumeText;
        this.skills = new ArrayList<>();
        this.matchedKeywords = new ArrayList<>();
        this.score = 0.0;
    }

    // ========== Getters and Setters ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public List<String> getMatchedKeywords() {
        return matchedKeywords;
    }

    public void setMatchedKeywords(List<String> matchedKeywords) {
        this.matchedKeywords = matchedKeywords;
    }

    @Override
    public String toString() {
        return "Candidate{name='" + name + "', score=" + score + "}";
    }
}
