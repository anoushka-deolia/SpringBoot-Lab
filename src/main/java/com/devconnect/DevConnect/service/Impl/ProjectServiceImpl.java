package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProjectOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findByTechStackSkill(skill.trim()).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Developer not found with id " + developerId);
        }
        return projectRepository.findAllByDeveloperId(developerId).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        // Resolve related IDs through the repository before assigning relationships.
        Developer owner = findDeveloperOrThrow(request.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(
                request.getProjectTitle(), owner.getDeveloperId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This owner already has a project titled '" + request.getProjectTitle() + "'");
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(skillResolver.resolve(request.getTechStack()));
        project.addMembers(buildMembers(project, owner, request.getMembers()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProjectOrThrow(id);
        checkTitleIsFree(project, request.getProjectTitle());

        // PUT replaces every editable field. id, owner, members and createdAt are kept.
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProjectOrThrow(id);

        if (request.getProjectTitle() != null) {
            checkTitleIsFree(project, request.getProjectTitle());
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getTechStack() != null) project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    /** Owner is always added as OWNER; other members default to CONTRIBUTOR. Duplicates are skipped. */
    private List<ProjectMember> buildMembers(Project project, Developer owner,
                                             List<ProjectMemberRequestDTO> requested) {
        List<ProjectMember> members = new ArrayList<>();
        Set<Long> seen = new HashSet<>();

        members.add(new ProjectMember(owner, project, ProjectMemberRole.OWNER));
        seen.add(owner.getDeveloperId());

        if (requested != null) {
            for (ProjectMemberRequestDTO m : requested) {
                if (m == null || m.getDeveloperId() == null || !seen.add(m.getDeveloperId())) {
                    continue;
                }
                Developer developer = findDeveloperOrThrow(m.getDeveloperId());
                ProjectMemberRole role = m.getRole() != null ? m.getRole() : ProjectMemberRole.CONTRIBUTOR;
                members.add(new ProjectMember(developer, project, role));
            }
        }
        return members;
    }

    private void checkTitleIsFree(Project project, String newTitle) {
        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
                newTitle, project.getOwner().getDeveloperId(), project.getProjectId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This owner already has a project titled '" + newTitle + "'");
        }
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Project not found with id " + id));
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Developer not found with id " + id));
    }
}
