package com.exe.morphia3d.service;

import com.exe.morphia3d.dto.request.AIGenerateRequest;
import com.exe.morphia3d.dto.response.AIGenerateResponse;

public interface AIGenerateService {

    /**
     * Gọi API AI generate bên ngoài và trả về kết quả.
     *
     * @param request yêu cầu tạo hình AI
     * @return phản hồi từ API AI
     */
    AIGenerateResponse generate(AIGenerateRequest request);
}
