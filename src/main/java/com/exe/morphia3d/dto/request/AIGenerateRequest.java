package com.exe.morphia3d.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AIGenerateRequest {

    @NotBlank(message = "Prompt không được để trống")
    @Size(max = 2000, message = "Prompt tối đa 2000 ký tự")
    private String prompt;

    private String model;

    private Integer width;

    private Integer height;
}
