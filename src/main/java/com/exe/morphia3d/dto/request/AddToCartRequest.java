package com.exe.morphia3d.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddToCartRequest {

    @NotNull(message = "Mã mô hình không được để trống")
    private Integer modelId;

    @NotNull(message = "Mã đánh giá giá không được để trống")
    private Integer estimateId;

    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private Integer quantity = 1;
}
