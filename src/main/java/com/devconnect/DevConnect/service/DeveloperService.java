package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    /** @throws org.springframework.web.server.ResponseStatusException 404 if not found */
    DeveloperResponseDTO getDeveloperById(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    /** @throws org.springframework.web.server.ResponseStatusException 409 on duplicate email/phone */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);

    /** Full update (PUT). 404 if missing, 409 if email/phone belongs to another developer. */
    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request);

    /** Partial update (PATCH). Null fields are left unchanged. */
    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}
