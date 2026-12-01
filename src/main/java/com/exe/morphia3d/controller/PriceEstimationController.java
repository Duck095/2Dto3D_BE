package com.exe.morphia3d.controller;

import com.exe.morphia3d.dto.request.PriceEstimationRequest;
import com.exe.morphia3d.dto.response.PriceEstimationResponse;
import com.exe.morphia3d.security.UserPrincipal;
import com.exe.morphia3d.service.PriceEstimationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/price-estimation")
@RequiredArgsConstructor
public class PriceEstimationController {

    private final PriceEstimationService priceEstimationService;

    /**
     * Tính giá in 3D dựa trên công thức trong cong-thuc.md.
     * Không lưu vào database, chỉ trả về kết quả ước tính.
     *
     * @param request yêu cầu tính giá
     * @return kết quả ước tính giá
     */
    @PostMapping("/estimate")
    public ResponseEntity<PriceEstimationResponse> estimatePrice(
            @Valid @RequestBody PriceEstimationRequest request) {
        PriceEstimationResponse response = priceEstimationService.estimatePrice(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Tính giá và lưu kết quả vào database.
     *
     * @param request yêu cầu tính giá
     * @return kết quả đã lưu kèm ID
     */
    @PostMapping
    public ResponseEntity<PriceEstimationResponse> saveEstimation(
            Authentication authentication,
            @Valid @RequestBody PriceEstimationRequest request) {
        Integer userId = currentUserId(authentication);
        PriceEstimationResponse response = priceEstimationService.estimatePrice(request);
        PriceEstimationResponse saved = priceEstimationService.saveEstimation(response);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    private Integer currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new org.springframework.security.access.AccessDeniedException("Authenticated user principal is required");
        }
        return principal.getId();
    }
}
