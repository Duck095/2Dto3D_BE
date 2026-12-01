package com.exe.morphia3d.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceEstimationResponse {

    private Integer id;
    private Integer modelId;
    private String modelName;
    private String modelSlug;
    private Integer materialId;
    private String materialName;
    private Integer printerId;
    private String printerName;

    private Double volumeCm3; // Thể tích (cm³)
    private Double weightGram; // Khối lượng (g)
    private Double printTimeHours; // Thời gian in (giờ)

    private Double materialCost; // Chi phí vật liệu (VNĐ)
    private Double machineCost; // Chi phí khấu hao máy (VNĐ)
    private Double electricityCost; // Chi phí điện (VNĐ)
    private Double laborCost; // Chi phí nhân công (VNĐ)
    private Double setupFee; // Phí setup (VNĐ)

    private Double totalPrice; // Tổng giá (VNĐ)

    private LocalDateTime estimatedAt;

    // Helper methods for frontend
    public Double getFormattedVolumeCm3() {
        return volumeCm3 != null ? round(volumeCm3, 2) : null;
    }

    public Double getFormattedWeightGram() {
        return weightGram != null ? round(weightGram, 2) : null;
    }

    public Double getFormattedPrintTimeHours() {
        return printTimeHours != null ? round(printTimeHours, 2) : null;
    }

    public Double getFormattedTotalPrice() {
        return totalPrice != null ? round(totalPrice, 0) : null;
    }

    private Double round(Double value, int places) {
        if (value == null) return null;
        return BigDecimal.valueOf(value)
                .setScale(places, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
