package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

/**
 * Body for PUT /api/v1/projects/{id} — a FULL replacement of the editable fields.
 * githubUrl / techStack left out or null are cleared.
 * Owner and members are fixed at creation and are not changed by PUT.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required")
    @Size(max = 200)
    private String projectTitle;

    @NotBlank(message = "Description is required")
    private String description;

    @URL
    private String githubUrl;

    private List<String> techStack;

    public UpdateProjectRequestDTO() {}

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
