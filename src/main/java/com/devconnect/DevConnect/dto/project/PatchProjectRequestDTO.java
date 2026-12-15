package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Body for PATCH /api/v1/projects/{id} — a PARTIAL update.
 * Only non-null fields are applied; omitted fields and explicit nulls are left unchanged.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;

    private String description;

    private String githubUrl;

    private List<String> techStack;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

}
