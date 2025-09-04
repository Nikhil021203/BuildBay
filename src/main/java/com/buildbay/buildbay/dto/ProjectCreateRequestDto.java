package com.buildbay.buildbay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProjectCreateRequestDto {

    @NotBlank
    @Size(min = 3, max = 200)
    private String name;

    @Size(max = 512)
    private String shortDescription;

    private String description;

    private String thumbnailUrl;

    @PositiveOrZero
    private Double price = 0.0;

    private String currency = "INR";
}
