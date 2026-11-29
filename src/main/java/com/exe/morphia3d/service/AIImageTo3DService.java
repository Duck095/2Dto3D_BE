package com.exe.morphia3d.service;

import com.exe.morphia3d.dto.request.AIImageTo3DRequest;
import com.exe.morphia3d.dto.response.AIImageTo3DResponse;
import org.springframework.web.multipart.MultipartFile;

public interface AIImageTo3DService {

    AIImageTo3DResponse generate(MultipartFile imageFile, AIImageTo3DRequest request);
}
