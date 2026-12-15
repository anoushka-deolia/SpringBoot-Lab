package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body for PATCH /api/v1/developers/{id} — a PARTIAL update.
 * Only non-null fields are applied. Omitted fields AND fields sent as explicit
 * null are both left unchanged (use PUT to clear a value).
 * Sending "skills": [] replaces the skill list with an empty one.
 */
public class PatchDeveloperRequestDTO {

    private String name;

    private String email;

    private String phoneNumber;

    private String bio;

    private String githubUrl;

    private String linkedInUrl;

    private Double yearsOfExperience;

    private List<String> skills;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

}
