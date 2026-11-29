package com.exe.morphia3d.service.impl;

import com.exe.morphia3d.config.AITextTo3DProperties;
import com.exe.morphia3d.dto.request.AITextTo3DRequest;
import com.exe.morphia3d.dto.response.AITextTo3DResponse;
import com.exe.morphia3d.service.AITextTo3DService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
public class AITextTo3DServiceImpl implements AITextTo3DService {

    private final RestTemplate restTemplate;
    private final AITextTo3DProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AITextTo3DServiceImpl(
            @Qualifier("aiTextTo3DRestTemplate") RestTemplate restTemplate,
            AITextTo3DProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    @Override
    public AITextTo3DResponse generate(AITextTo3DRequest request) {
        String url = properties.getApiUrl() + "/generate";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("prompt", request.getPrompt());
        if (request.getModel() != null) {
            body.put("model", request.getModel());
        }
        if (request.getQuality() != null) {
            body.put("quality", request.getQuality());
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return parseSuccessResponse(response.getBody(), request.getModel());
            } else {
                return AITextTo3DResponse.builder()
                        .jobId("job-" + System.currentTimeMillis())
                        .status("FAILED")
                        .errorMessage("API returned " + response.getStatusCode() + ": " + response.getBody())
                        .model(request.getModel())
                        .generatedAt(LocalDateTime.now())
                        .build();
            }

        } catch (Exception ex) {
            log.error("AI text-to-3D failed", ex);
            return AITextTo3DResponse.builder()
                    .jobId("job-" + System.currentTimeMillis())
                    .status("FAILED")
                    .errorMessage(ex.getMessage())
                    .model(request.getModel())
                    .generatedAt(LocalDateTime.now())
                    .build();
        }
    }

    private AITextTo3DResponse parseSuccessResponse(String body, String model) {
        try {
            JsonNode node = objectMapper.readTree(body);

            String jobId = node.path("jobId").asText();
            if (jobId == null || jobId.isBlank()) {
                jobId = node.path("job_id").asText();
            }
            if (jobId == null || jobId.isBlank()) {
                jobId = "job-" + System.currentTimeMillis();
            }

            String status = node.path("status").asText();
            if (status == null || status.isBlank()) {
                status = node.path("state").asText();
            }
            if (status == null || status.isBlank()) {
                status = "COMPLETED";
            }

            String model3dUrl = node.path("model3dUrl").asText();
            if (model3dUrl == null || model3dUrl.isBlank()) {
                model3dUrl = node.path("model_url").asText();
            }
            if (model3dUrl == null || model3dUrl.isBlank()) {
                model3dUrl = node.path("glb_url").asText();
            }
            if (model3dUrl == null || model3dUrl.isBlank()) {
                model3dUrl = node.path("url").asText();
            }

            String generatedAt = node.path("generatedAt").asText();
            if (generatedAt == null || generatedAt.isBlank()) {
                generatedAt = node.path("created_at").asText();
            }

            return AITextTo3DResponse.builder()
                    .jobId(jobId)
                    .status(status)
                    .model3dUrl(model3dUrl)
                    .model(model)
                    .generatedAt(parseLocalDateTime(generatedAt))
                    .errorMessage(null)
                    .build();

        } catch (Exception ex) {
            log.warn("Failed to parse AI response, treating body as raw URL", ex);
            return AITextTo3DResponse.builder()
                    .jobId("job-" + System.currentTimeMillis())
                    .status("COMPLETED")
                    .model3dUrl(body.trim())
                    .model(model)
                    .generatedAt(LocalDateTime.now())
                    .errorMessage(null)
                    .build();
        }
    }

    private LocalDateTime parseLocalDateTime(String value) {
        if (value == null || value.isBlank()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(value);
        } catch (Exception ex) {
            return LocalDateTime.now();
        }
    }
}
