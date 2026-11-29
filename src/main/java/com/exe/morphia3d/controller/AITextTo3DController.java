package com.exe.morphia3d.controller;

import com.exe.morphia3d.dto.request.AITextTo3DRequest;
import com.exe.morphia3d.dto.response.AITextTo3DResponse;
import com.exe.morphia3d.service.AITextTo3DService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai-text-to-3d")
@RequiredArgsConstructor
public class AITextTo3DController {

    private final AITextTo3DService aiTextTo3DService;

    @PostMapping
    public ResponseEntity<AITextTo3DResponse> generate(@Valid @RequestBody AITextTo3DRequest request) {
        AITextTo3DResponse response = aiTextTo3DService.generate(request);
        return ResponseEntity.ok(response);
    }
}
