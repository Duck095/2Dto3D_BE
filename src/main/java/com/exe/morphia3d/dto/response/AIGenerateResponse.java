package com.exe.morphia3d.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIGenerateResponse {

    private String jobId;

    private String status;

    private String imageUrl;

    private String model;

    private LocalDateTime generatedAt;

    private String errorMessage;
}
