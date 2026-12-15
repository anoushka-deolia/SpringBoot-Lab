package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

/**
 * Body for POST /api/v1/projects.
 * ownerId must be an existing developer. techStack is a list of skill names
 * (unknown names are created). members are optional extra developers by ID.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Project title is required")
    @Size(max = 200)
    private String projectTitle;

    @NotBlank(message = "Description is required")
    private String description;

    @URL
    private String githubUrl;

    @NotNull(message = "ownerId is required")
    private Long ownerId;

    private List<String> techStack;

    @Valid
    private List<ProjectMemberRequestDTO> members;

    public CreateProjectRequestDTO() {}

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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
    }

}
