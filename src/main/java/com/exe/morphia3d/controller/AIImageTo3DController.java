package com.exe.morphia3d.controller;

import com.exe.morphia3d.dto.request.AIImageTo3DRequest;
import com.exe.morphia3d.dto.response.AIImageTo3DResponse;
import com.exe.morphia3d.service.AIImageTo3DService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai-image-to-3d")
@RequiredArgsConstructor
public class AIImageTo3DController {

    private final AIImageTo3DService aiImageTo3DService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AIImageTo3DResponse> generate(
            @RequestPart("file") MultipartFile imageFile,
            @RequestPart(value = "data", required = false) AIImageTo3DRequest request
    ) {
        if (request == null) {
            request = new AIImageTo3DRequest();
        }
        AIImageTo3DResponse response = aiImageTo3DService.generate(imageFile, request);
        return ResponseEntity.ok(response);
    }
}
