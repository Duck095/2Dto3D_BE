# Nghiên cứu nhựa và chatbot

## Công thức tính giá in 3D


Thành phần | Định nghĩa | Nguồn
V | Thể tích (mm³ → cm³) | Công thức hình học cơ bản
ρ | Khối lượng riêng | Data sheet vật liệu (PLA: 1.24, ABS: 1.04)
0.95 | Hệ số hao hụt 5% | Kinh nghiệm in 3D (cắt đầu, sấy, lỗi)
Pw(L) | Đơn giá theo LEVEL | Việt Nam 2026 (500-1.000 VNĐ/g)
Rate | Tốc độ đắp | Data máy in (PLA: 20, ABS: 12 cm³/giờ)
Pt | Phí khấu hao | Kinh nghiệm dịch vụ (50.000-100.000 VNĐ/giờ)
S | Phí setup | Kinh nghiệm dịch vụ (30.000-50.000 VNĐ)

## Các công thức được trình bày trong hình ảnh của tài liệu

### 1. Công thức tổng tính giá in 3D

$$G = W \times P_w + T \times (P_t + P_e) + S$$

- $G$: Giá in (VNĐ), tổng giá khách phải trả.
- $W$: Khối lượng vật liệu (g).
- $P_w$: Đơn giá vật liệu (VNĐ/g), tùy loại nhựa.
- $T$: Thời gian in (giờ).
- $P_t$: Phí khấu hao máy (VNĐ/giờ).
- $P_e$: Phí điện (VNĐ/giờ).
- $S$: Phí setup (VNĐ).

### 2. Công thức tính khối lượng vật liệu

$$W = V \times \rho \times 0.95$$

- $W$: Khối lượng vật liệu (g).
- $V$: Thể tích sản phẩm (cm³).
- $\rho$: Khối lượng riêng (g/cm³); tài liệu nêu PLA = 1.24, ABS = 1.04, PETG = 1.24.
- $0.95$: Hệ số hao hụt 5% theo tài liệu.

### 3. Công thức tính thể tích

$$V = \frac{H \times W \times L}{1000}$$

- $H$: Chiều cao (mm); $W$: Chiều rộng (mm); $L$: Chiều dài (mm).
- Quy đổi: 1 cm³ = 1000 mm³.

### 4. Công thức tính thời gian in

$$T = \frac{V}{Rate}$$

Tài liệu nêu tốc độ đắp tham khảo: PLA = 20 cm³/giờ, ABS = 12 cm³/giờ, PETG = 12 cm³/giờ.

### 5. Công thức tính tiền điện

$$P_e = P_{kWh} \times P_{power}$$

Ví dụ trong tài liệu: giá điện 3.000 VNĐ/kWh, máy tiêu thụ 0.25 kWh/giờ, suy ra 750 VNĐ/giờ.

### 6. Công thức thời gian theo tốc độ in

$$T = \frac{H \times W \times L}{60 \times V_{sp} \times L_h}$$

- $V_{sp}$: Tốc độ in (mm/s); tài liệu nêu PLA khoảng 65 mm/s, ABS và PETG khoảng 50 mm/s.
- $L_h$: Độ cao lớp in (mm), mặc định 0.2 mm theo tài liệu.

### 7. Công thức gộp cuối cùng

$$G = \left(\frac{H \times W \times L}{1000} \times \rho \times 0.95\right) \times P_w + \left(\frac{H \times W \times L}{1000 \times Rate}\right) \times (P_t + P_e) + S$$

> Lưu ý: Tài liệu gốc có chứa các hình ảnh công thức; phần trên đã được chép lại thành văn bản Markdown để dễ đọc và chỉnh sửa.
