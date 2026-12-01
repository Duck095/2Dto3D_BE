package com.exe.morphia3d.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PriceEstimationRequest {

    @NotNull(message = "Mã mô hình không được để trống")
    private Integer modelId;

    @NotNull(message = "Mã vật liệu không được để trống")
    private Integer materialId;

    private Integer printerId; // Có thể để null

    @NotBlank(message = "Loại nhựa không được để trống")
    private String materialType; // PLA, ABS, PETG

    @NotNull(message = "Đơn giá vật liệu không được để trống")
    @Min(value = 0, message = "Đơn giá phải lớn hơn 0")
    private Double unitPricePerGram; // VNĐ/g

    @NotNull(message = "Phí setup không được để trống")
    @Min(value = 0, message = "Phí setup phải lớn hơn 0")
    private Double setupFee; // VNĐ
}
