package com.buildbay.buildbay.dto;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProjectUpdateRequestDto {

    @Size(min = 3, max = 200)
    private String name;

    @Size(max = 512)
    private String shortDescription;

    private String description;

    private String thumbnailUrl;

    @PositiveOrZero
    private Double price;

    private String currency;
}
