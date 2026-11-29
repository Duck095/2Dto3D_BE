package com.exe.morphia3d.service.impl;

import com.exe.morphia3d.config.AIGenerateProperties;
import com.exe.morphia3d.dto.request.AIGenerateRequest;
import com.exe.morphia3d.dto.response.AIGenerateResponse;
import com.exe.morphia3d.service.AIGenerateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIGenerateServiceImpl implements AIGenerateService {

    private final RestTemplate restTemplate;
    private final AIGenerateProperties properties;

    @Override
    public AIGenerateResponse generate(AIGenerateRequest request) {
        String url = properties.getApiUrl() + "/generate";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());

        Map<String, Object> body = Map.of(
                "prompt", request.getPrompt(),
                "model", request.getModel(),
                "width", request.getWidth(),
                "height", request.getHeight()
        );

        HttpEntity<?> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            return AIGenerateResponse.builder()
                    .jobId("job-" + System.currentTimeMillis())
                    .status(response.getStatusCode().is2xxSuccessful() ? "COMPLETED" : "FAILED")
                    .imageUrl(parseImageUrl(response.getBody()))
                    .model(request.getModel())
                    .generatedAt(LocalDateTime.now())
                    .errorMessage(response.getStatusCode().is2xxSuccessful() ? null : response.getBody())
                    .build();

        } catch (Exception ex) {
            log.error("AI generate failed", ex);
            return AIGenerateResponse.builder()
                    .jobId("job-" + System.currentTimeMillis())
                    .status("FAILED")
                    .errorMessage(ex.getMessage())
                    .generatedAt(LocalDateTime.now())
                    .build();
        }
    }

    private String parseImageUrl(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        return body.trim();
    }
}
