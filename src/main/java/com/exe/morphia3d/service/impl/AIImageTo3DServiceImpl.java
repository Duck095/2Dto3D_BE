package com.exe.morphia3d.service.impl;

import com.exe.morphia3d.config.AIImageTo3DProperties;
import com.exe.morphia3d.dto.request.AIImageTo3DRequest;
import com.exe.morphia3d.dto.response.AIImageTo3DResponse;
import com.exe.morphia3d.service.AIImageTo3DService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
public class AIImageTo3DServiceImpl implements AIImageTo3DService {

    private final RestTemplate restTemplate;
    private final AIImageTo3DProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AIImageTo3DServiceImpl(
            @Qualifier("aiImageTo3DRestTemplate") RestTemplate restTemplate,
            AIImageTo3DProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    @Override
    public AIImageTo3DResponse generate(MultipartFile imageFile, AIImageTo3DRequest request) {
        String url = properties.getApiUrl() + "/generate";

        try {
            MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();

            ByteArrayResource fileResource = new ByteArrayResource(imageFile.getBytes()) {
                @Override
                public String getFilename() {
                    return imageFile.getOriginalFilename();
                }
            };
            parts.add("file", fileResource);

            if (request.getPrompt() != null && !request.getPrompt().isBlank()) {
                parts.add("prompt", request.getPrompt());
            }
            if (request.getModel() != null && !request.getModel().isBlank()) {
                parts.add("model", request.getModel());
            }
            if (request.getQuality() != null) {
                parts.add("quality", request.getQuality());
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(properties.getApiKey());

            HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(parts, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return parseSuccessResponse(response.getBody(), request.getModel());
            } else {
                return AIImageTo3DResponse.builder()
                        .jobId("job-" + System.currentTimeMillis())
                        .status("FAILED")
                        .errorMessage("API returned " + response.getStatusCode() + ": " + response.getBody())
                        .model(request.getModel())
                        .generatedAt(LocalDateTime.now())
                        .build();
            }

        } catch (Exception ex) {
            log.error("AI image-to-3D failed", ex);
            return AIImageTo3DResponse.builder()
                    .jobId("job-" + System.currentTimeMillis())
                    .status("FAILED")
                    .errorMessage(ex.getMessage())
                    .model(request.getModel())
                    .generatedAt(LocalDateTime.now())
                    .build();
        }
    }

    private AIImageTo3DResponse parseSuccessResponse(String body, String model) {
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

            return AIImageTo3DResponse.builder()
                    .jobId(jobId)
                    .status(status)
                    .model3dUrl(model3dUrl)
                    .model(model)
                    .generatedAt(parseLocalDateTime(generatedAt))
                    .errorMessage(null)
                    .build();

        } catch (Exception ex) {
            log.warn("Failed to parse AI image-to-3D response, treating body as raw URL", ex);
            return AIImageTo3DResponse.builder()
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
