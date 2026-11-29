package com.exe.morphia3d.dto.response;

import com.exe.morphia3d.dto.request.AIModelRequest;
import com.exe.morphia3d.dto.request.ModelImageRequest;
import com.exe.morphia3d.dto.request.ModelPartRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIImageTo3DResponse {

    private String jobId;

    private String status; // PENDING, PROCESSING, COMPLETED, FAILED

    private String model3dUrl; // URL file .glb / .obj

    private String model; // tên mô hình AI đã sử dụng

    private LocalDateTime generatedAt;

    private String errorMessage;

    // ---- Thông tin cần thiết để lưu vào DB qua AIModelRequest ----

    private String name; // tên model 3D

    private String slug; // slug URL-friendly

    private String description; // mô tả model

    private String category; // thể loại

    private Double sizeXMm;

    private Double sizeYMm;

    private Double sizeZMm;

    private Double weight;

    @Builder.Default
    private List<ModelPartRequest> modelParts = new ArrayList<>(); // các bộ phận của model

    @Builder.Default
    private List<ModelImageRequest> images = new ArrayList<>(); // ảnh preview/model

    /**
     * Chuyển đổi sang AIModelRequest để lưu vào DB.
     *
     * @param ownerId ID người sở hữu model
     * @return AIModelRequest đã điền thông tin từ phản hồi AI
     */
    public AIModelRequest toAIModelRequest(Integer ownerId) {
        AIModelRequest request = new AIModelRequest();
        request.setOwnerId(ownerId);
        request.setName(this.name);
        request.setSlug(this.slug);
        request.setDescription(this.description);
        request.setFilePath3d(this.model3dUrl);
        request.setSizeXMm(this.sizeXMm);
        request.setSizeYMm(this.sizeYMm);
        request.setSizeZMm(this.sizeZMm);
        request.setWeight(this.weight);
        request.setCategory(this.category);
        request.setModelParts(this.modelParts != null ? this.modelParts : new ArrayList<>());
        request.setImages(this.images != null ? this.images : new ArrayList<>());
        return request;
    }
}
