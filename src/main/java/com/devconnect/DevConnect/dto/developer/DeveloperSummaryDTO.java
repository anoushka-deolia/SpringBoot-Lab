package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

/** Small, bounded view of a developer used inside project responses. */
public class DeveloperSummaryDTO {

    private Long id;

    private String name;

    public DeveloperSummaryDTO() {}

    public static DeveloperSummaryDTO from(Developer developer) {
        DeveloperSummaryDTO dto = new DeveloperSummaryDTO();
        dto.id = developer.getDeveloperId();
        dto.name = developer.getName();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
