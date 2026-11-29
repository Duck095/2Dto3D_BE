package com.exe.morphia3d.controller;

import com.exe.morphia3d.dto.request.AIGenerateRequest;
import com.exe.morphia3d.dto.response.AIGenerateResponse;
import com.exe.morphia3d.service.AIGenerateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai-generate")
@RequiredArgsConstructor
public class AIGenerateController {

    private final AIGenerateService aiGenerateService;

    @PostMapping
    public ResponseEntity<AIGenerateResponse> generate(@Valid @RequestBody AIGenerateRequest request) {
        AIGenerateResponse response = aiGenerateService.generate(request);
        return ResponseEntity.ok(response);
    }
}
