package com.exe.morphia3d.service;

import com.exe.morphia3d.dto.request.PriceEstimationRequest;
import com.exe.morphia3d.dto.response.PriceEstimationResponse;

public interface PriceEstimationService {

    /**
     * Tính giá in 3D dựa trên công thức trong cong-thuc.md.
     * Không lưu vào database, chỉ trả về kết quả tính toán.
     *
     * @param request yêu cầu tính giá
     * @return kết quả ước tính giá
     */
    PriceEstimationResponse estimatePrice(PriceEstimationRequest request);

    /**
     * Lưu kết quả ước tính giá vào database.
     *
     * @param response kết quả ước tính
     * @return response đã lưu kèm ID
     */
    PriceEstimationResponse saveEstimation(PriceEstimationResponse response);
}
