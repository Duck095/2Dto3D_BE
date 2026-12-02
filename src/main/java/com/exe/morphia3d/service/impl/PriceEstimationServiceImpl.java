package com.exe.morphia3d.service.impl;

import com.exe.morphia3d.dto.request.PriceEstimationRequest;
import com.exe.morphia3d.dto.response.PriceEstimationResponse;
import com.exe.morphia3d.entity.Material;
import com.exe.morphia3d.entity.Model3d;
import com.exe.morphia3d.entity.Printer;
import com.exe.morphia3d.entity.PriceEstimation;
import com.exe.morphia3d.repository.MaterialRepository;
import com.exe.morphia3d.repository.Model3dRepository;
import com.exe.morphia3d.repository.PrinterRepository;
import com.exe.morphia3d.repository.PriceEstimationRepository;
import com.exe.morphia3d.service.PriceEstimationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class PriceEstimationServiceImpl implements PriceEstimationService {

    private final Model3dRepository modelRepository;
    private final MaterialRepository materialRepository;
    private final PrinterRepository printerRepository;
    private final PriceEstimationRepository estimationRepository;

    // Hệ số hao hụt 5%
    private static final double WASTE_FACTOR = 0.95;

    // Khối lượng riêng (g/cm³)
    private static final double DENSITY_PLA = 1.24;
    private static final double DENSITY_ABS = 1.04;
    private static final double DENSITY_PETG = 1.24;

    // Tốc độ đắp (cm³/giờ)
    private static final double RATE_PLA = 20.0;
    private static final double RATE_ABS = 12.0;
    private static final double RATE_PETG = 12.0;

    // Giá trị cố định theo quy định dịch vụ
    private static final double MACHINE_DEPRECIATION_PER_HOUR = 50000.0; // VNĐ/giờ
    private static final double ELECTRICITY_COST_PER_HOUR = 750.0; // VNĐ/giờ

    @Override
    public PriceEstimationResponse estimatePrice(PriceEstimationRequest request) {
        Model3d model = modelRepository.findById(request.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Mô hình không tồn tại"));

        Double sizeX = model.getSizeXMm();
        Double sizeY = model.getSizeYMm();
        Double sizeZ = model.getSizeZMm();

        if (sizeX == null || sizeY == null || sizeZ == null) {
            throw new IllegalArgumentException("Mô hình không có thông tin kích thước");
        }

        // 1. Tính thể tích (cm³): V = H × W × L / 1000
        double volumeCm3 = (sizeX * sizeY * sizeZ) / 1000.0;

        // 2. Xác định khối lượng riêng và tốc độ đắp theo loại nhựa
        double density = getDensity(request.getMaterialType());
        double rate = getRate(request.getMaterialType());

        // 3. Tính khối lượng (g): W = V × ρ × 0.95
        double weightGram = volumeCm3 * density * WASTE_FACTOR;

        // 4. Tính thời gian in (giờ): T = V / Rate
        double printTimeHours = volumeCm3 / rate;

        // 5. Tính các thành phần giá (giá trị cố định)
        double unitPrice = request.getUnitPricePerGram();
        double setupFee = request.getSetupFee();

        double materialCost = weightGram * unitPrice;
        double machineCost = printTimeHours * MACHINE_DEPRECIATION_PER_HOUR;
        double electricity = printTimeHours * ELECTRICITY_COST_PER_HOUR;
        double laborCost = 0.0;

        // 6. Tổng giá: G = W × Pw + T × (Pt + Pe) + S
        double totalPrice = materialCost + machineCost + electricity + laborCost + setupFee;

        return PriceEstimationResponse.builder()
                .modelId(model.getId())
                .modelName(model.getName())
                .modelSlug(model.getSlug())
                .materialId(request.getMaterialId())
                .printerId(request.getPrinterId()) // Có thể null
                .volumeCm3(round(volumeCm3, 2))
                .weightGram(round(weightGram, 2))
                .printTimeHours(round(printTimeHours, 2))
                .materialCost(round(materialCost, 0))
                .machineCost(round(machineCost, 0))
                .electricityCost(round(electricity, 0))
                .laborCost(round(laborCost, 0))
                .setupFee(round(setupFee, 0))
                .totalPrice(round(totalPrice, 0))
                .estimatedAt(LocalDateTime.now())
                .build();
    }

    @Override
    public PriceEstimationResponse saveEstimation(PriceEstimationResponse response) {
        Model3d model = modelRepository.findById(response.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Mô hình không tồn tại"));

        Material material = materialRepository.findById(response.getMaterialId())
                .orElseThrow(() -> new IllegalArgumentException("Vật liệu không tồn tại"));

        Printer printer = null;
        if (response.getPrinterId() != null) {
            printer = printerRepository.findById(response.getPrinterId())
                    .orElseThrow(() -> new IllegalArgumentException("Máy in không tồn tại"));
        }

        PriceEstimation estimation = PriceEstimation.builder()
                .model(model)
                .material(material)
                .printer(printer) // Có thể null
                .materialCost(response.getMaterialCost())
                .printTimeHours(response.getPrintTimeHours())
                .laborCost(response.getLaborCost())
                .totalPrice(response.getTotalPrice())
                .estimatedAt(response.getEstimatedAt())
                .build();

        PriceEstimation saved = estimationRepository.save(estimation);

        return PriceEstimationResponse.builder()
                .id(saved.getId())
                .modelId(saved.getModel().getId())
                .modelName(saved.getModel().getName())
                .modelSlug(saved.getModel().getSlug())
                .materialId(saved.getMaterial().getId())
                .materialName(saved.getMaterial().getName())
                .printerId(saved.getPrinter() != null ? saved.getPrinter().getId() : null)
                .printerName(saved.getPrinter() != null ? saved.getPrinter().getName() : null)
                .volumeCm3(response.getVolumeCm3())
                .weightGram(response.getWeightGram())
                .printTimeHours(response.getPrintTimeHours())
                .materialCost(saved.getMaterialCost())
                .machineCost(response.getMachineCost())
                .electricityCost(response.getElectricityCost())
                .laborCost(saved.getLaborCost())
                .setupFee(response.getSetupFee())
                .totalPrice(saved.getTotalPrice())
                .estimatedAt(saved.getEstimatedAt())
                .build();
    }

    private double getDensity(String materialType) {
        if (materialType == null) return DENSITY_PLA;
        switch (materialType.toUpperCase()) {
            case "ABS": return DENSITY_ABS;
            case "PETG": return DENSITY_PETG;
            case "PLA":
            default: return DENSITY_PLA;
        }
    }

    private double getRate(String materialType) {
        if (materialType == null) return RATE_PLA;
        switch (materialType.toUpperCase()) {
            case "ABS": return RATE_ABS;
            case "PETG": return RATE_PETG;
            case "PLA":
            default: return RATE_PLA;
        }
    }

    private double round(double value, int places) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return 0.0;
        return BigDecimal.valueOf(value)
                .setScale(places, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
