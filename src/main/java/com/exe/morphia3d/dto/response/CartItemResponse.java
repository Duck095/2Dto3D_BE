package com.exe.morphia3d.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {

    private Integer id;
    private Integer modelId;
    private String modelName;
    private String modelSlug;
    private Double totalPrice;
    private Integer quantity;
    private LocalDateTime addedAt;
}
