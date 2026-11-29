package com.exe.morphia3d.dto.request;

import lombok.Data;

@Data
public class AIImageTo3DRequest {

    private String prompt;

    private String model;

    private Integer quality;
}
