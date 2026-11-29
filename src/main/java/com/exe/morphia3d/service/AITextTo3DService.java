package com.exe.morphia3d.service;

import com.exe.morphia3d.dto.request.AITextTo3DRequest;
import com.exe.morphia3d.dto.response.AITextTo3DResponse;

public interface AITextTo3DService {

    AITextTo3DResponse generate(AITextTo3DRequest request);
}
