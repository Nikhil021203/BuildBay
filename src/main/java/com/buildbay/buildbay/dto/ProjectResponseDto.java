package com.buildbay.buildbay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProjectResponseDto {
    private Long id;
    private String name;
    private String shortDescription;
    private String description;
    private String thumbnailUrl;
    private Double price;
    private String currency;
    private String ownerUsername;
}
