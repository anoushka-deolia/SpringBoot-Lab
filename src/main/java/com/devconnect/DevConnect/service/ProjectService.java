package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    /** 404 if the project does not exist. */
    ProjectResponseDTO getProjectById(Long id);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /** Projects the developer owns or is a member of. 404 if the developer does not exist. */
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    /** 404 if owner/member developer is missing, 409 if the owner already has a project with this title. */
    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    /** Full update (PUT). */
    ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request);

    /** Partial update (PATCH). Null fields are left unchanged. */
    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request);
}
