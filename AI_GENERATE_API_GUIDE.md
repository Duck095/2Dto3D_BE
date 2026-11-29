# 🤖 Hướng dẫn tích hợp API AI Generate Model 3D (Frontend)

> Tài liệu này hướng dẫn đội frontend gọi 2 API tạo **mô hình 3D** bằng AI từ backend Morphia3D:
> 1. **Text-to-3D:** Sinh model 3D từ mô tả văn bản (prompt).
> 2. **Image-to-3D:** Sinh model 3D từ ảnh upload + prompt tùy chọn.

Cả 2 API đều trả về đầy đủ thông tin để frontend có thể **lưu vào database** (gắn với `AIModelRequest`).

---

## 1. Danh sách endpoint

| Method | Endpoint | Content-Type | Mô tả |
|--------|----------|--------------|-------|
| `POST` | `/api/ai-text-to-3d` | `application/json` | Sinh model 3D từ prompt văn bản |
| `POST` | `/api/ai-image-to-3d` | `multipart/form-data` | Sinh model 3D từ ảnh upload + prompt tùy chọn |

> **Base URL:** `{BACKEND_URL}` (ví dụ: `https://morphia-3d-be.onrender.com` hoặc `http://localhost:8080` dev)

---

## 2. Header yêu cầu (cả 2 endpoint)

| Header | Giá trị | Bắt buộc | Ghi chú |
|--------|---------|----------|---------|
| `Content-Type` | `application/json` hoặc `multipart/form-data` | Có | Tuỳ theo endpoint |
| `Authorization` | `Bearer <access_token>` | Có | Lấy từ `POST /api/auth/login` |
| `Accept` | `application/json` | Không | Khuyên dùng |

> Cả 2 endpoint yêu cầu đăng nhập, vai trò **ADMIN** hoặc **USER**.

---

## 3. API 1: Text-to-3D (`/api/ai-text-to-3d`)

### Request Body

```json
{
  "prompt": "A futuristic 3D chair, minimalist, white background",
  "model": "stable-diffusion-3d",
  "quality": 2
}
```

| Trường | Kiểu | Bắt buộc | Mặc định | Mô tả |
|--------|------|----------|----------|-------|
| `prompt` | String | **Có** | - | Mô tả mô hình 3D muốn AI tạo (tối đa 2000 ký tự) |
| `model` | String | Không | (theo server) | Mã mô hình AI (ví dụ: `stable-diffusion-3d`, `tripo`, ...) |
| `quality` | Integer | Không | `2` | Chất lượng sinh (1-3) |

**Ví dụ request tối thiểu:**
```json
{
  "prompt": "A cute 3D cat, Pixar style"
}
```

### Ví dụ gọi (JavaScript / Fetch)

```javascript
const BASE_URL = 'https://morphia-3d-be.onrender.com';

async function generateAIModelFromText(prompt, options = {}) {
  const token = localStorage.getItem('token');

  const response = await fetch(`${BASE_URL}/api/ai-text-to-3d`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
      'Accept': 'application/json'
    },
    body: JSON.stringify({
      prompt,
      model: options.model || 'stable-diffusion-3d',
      quality: options.quality || 2
    })
  });

  if (!response.ok) {
    const errorBody = await response.json();
    throw new Error(errorBody.message || `HTTP ${response.status}`);
  }

  const data = await response.json();

  if (data.status === 'FAILED') {
    throw new Error(data.errorMessage || 'AI generate failed');
  }

  return data;
}
```

---

## 4. API 2: Image-to-3D (`/api/ai-image-to-3d`)

### Request Parts (`multipart/form-data`)

| Phần | Kiểu | Bắt buộc | Mô tả |
|------|------|----------|-------|
| `file` | `MultipartFile` (ảnh) | **Có** | Ảnh đầu vào để AI sinh model 3D |
| `data` | `AIImageTo3DRequest` (JSON) | Không | Thông tin bổ sung: `prompt`, `model`, `quality` |

**Ví dụ request:**
```
POST /api/ai-image-to-3d
Content-Type: multipart/form-data
Authorization: Bearer <token>

--boundary
Content-Disposition: form-data; name="file"; filename="chair.png"
Content-Type: image/png

<binary-dữ-liệu-ảnh>

--boundary
Content-Disposition: form-data; name="data"; Content-Type: application/json

{"prompt":"A futuristic 3D chair","model":"stable-diffusion-3d","quality":2}
--boundary--
```

### Ví dụ gọi (JavaScript / Fetch)

```javascript
async function generateAIModelFromImage(imageFile, options = {}) {
  const token = localStorage.getItem('token');

  const formData = new FormData();
  formData.append('file', imageFile);

  const dataPart = {
    prompt: options.prompt || '',
    model: options.model || 'stable-diffusion-3d',
    quality: options.quality || 2
  };
  formData.append('data', new Blob([JSON.stringify(dataPart)], { type: 'application/json' }));

  const response = await fetch(`${BASE_URL}/api/ai-image-to-3d`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Accept': 'application/json'
      // KHÔNG set Content-Type, để trình duyệt tự thiết lập boundary
    },
    body: formData
  });

  if (!response.ok) {
    const errorBody = await response.json();
    throw new Error(errorBody.message || `HTTP ${response.status}`);
  }

  const data = await response.json();

  if (data.status === 'FAILED') {
    throw new Error(data.errorMessage || 'AI generate failed');
  }

  return data;
}
```

---

## 5. Response Body (cả 2 endpoint)

### Thành công (HTTP 200)

```json
{
  "jobId": "job-1732899000000",
  "status": "COMPLETED",
  "model3dUrl": "https://cdn.example.com/ai/models/generated-xxx.glb",
  "model": "stable-diffusion-3d",
  "generatedAt": "2026-11-29T10:30:00",
  "errorMessage": null,
  "name": "Futuristic 3D Chair",
  "slug": "futuristic-3d-chair",
  "description": "A minimalist futuristic chair generated by AI",
  "category": "Furniture",
  "sizeXMm": 500.0,
  "sizeYMm": 500.0,
  "sizeZMm": 900.0,
  "weight": 5.0,
  "modelParts": [
    {
      "partName": "Seat",
      "partKey": "seat",
      "colorId": 1
    },
    {
      "partName": "Backrest",
      "partKey": "backrest",
      "colorId": 2
    }
  ],
  "images": [
    {
      "imagePath": "https://cdn.example.com/ai/images/preview.png",
      "isPrimary": true
    }
  ]
}
```

| Trường | Kiểu | Mô tả |
|--------|------|-------|
| `jobId` | String | Mã công việc tạo mô hình 3D (unique) |
| `status` | String | `COMPLETED` (thành công) hoặc `FAILED` (thất bại) |
| `model3dUrl` | String | **URL trực tiếp đến file model 3D** (`.glb`, `.obj`, ...). Dùng để render bằng `<model-viewer>`, `three.js`, `react-three-fiber`. |
| `model` | String | Tên mô hình AI đã sử dụng |
| `generatedAt` | String (ISO 8601) | Thời gian tạo mô hình |
| `errorMessage` | String | Thông báo lỗi nếu có (null khi thành công) |

### Thông tin để lưu vào DB (dùng cho `AIModelRequest`)

Các trường sau đây frontend có thể gửi tiếp đến endpoint **upload/lưu model** (`POST /api/ai-models` hoặc tương ứng) để lưu vào database:

| Trường | Kiểu | Mô tả |
|--------|------|-------|
| `name` | String | Tên model 3D |
| `slug` | String | Slug URL-friendly |
| `description` | String | Mô tả chi tiết model |
| `category` | String | Thể loại (ví dụ: `Furniture`, `Decor`) |
| `sizeXMm` | Double | Kích thước X (mm) |
| `sizeYMm` | Double | Kích thước Y (mm) |
| `sizeZMm` | Double | Kích thước Z (mm) |
| `weight` | Double | Trọng lượng |
| `modelParts` | List<ModelPartRequest> | Danh sách bộ phận của model |
| `images` | List<ModelImageRequest> | Danh sách ảnh preview/model |

#### Cấu trúc `ModelPartRequest`
```json
{
  "partName": "Seat",
  "partKey": "seat",
  "colorId": 1
}
```

| Trường | Kiểu | Mô tả |
|--------|------|-------|
| `partName` | String | Tên bộ phận |
| `partKey` | String | Mã bộ phận (unique trong model) |
| `colorId` | Integer | ID màu sắc (tùy chọn) |

#### Cấu trúc `ModelImageRequest`
```json
{
  "imagePath": "https://cdn.example.com/ai/images/preview.png",
  "isPrimary": true
}
```

| Trường | Kiểu | Mô tả |
|--------|------|-------|
| `imagePath` | String | URL hoặc đường dẫn ảnh |
| `isPrimary` | Boolean | Có phải ảnh đại diện không |

---

### Thất bại (HTTP 200, status FAILED)

```json
{
  "jobId": "job-1732899000001",
  "status": "FAILED",
  "model3dUrl": null,
  "model": null,
  "generatedAt": "2026-11-29T10:30:05",
  "errorMessage": "AI provider unreachable",
  "name": null,
  "slug": null,
  "description": null,
  "category": null,
  "sizeXMm": null,
  "sizeYMm": null,
  "sizeZMm": null,
  "weight": null,
  "modelParts": [],
  "images": []
}
```

### Lỗi validation (HTTP 400)

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Prompt không được để trống",
  "stackTrace": null
}
```

### Chưa đăng nhập (HTTP 401)

```json
{
  "timestamp": "2026-11-29T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required to access this resource"
}
```

---

## 6. Mã trạng thái HTTP

| Mã | Ý nghĩa | Hành động frontend |
|----|---------|-------------------|
| 200 | Yêu cầu đã xử lý | Kiểm tra `status` trong body (`COMPLETED` / `FAILED`) |
| 400 | Dữ liệu gửi lên sai | Hiển thị lỗi từ `message` |
| 401 | Chưa đăng nhập / token hết hạn | Yêu cầu người dùng đăng nhập lại |
| 403 | Không đủ quyền | Thông báo không có quyền truy cập |
| 500 | Lỗi server | Thông báo lỗi hệ thống, thử lại sau |

---

## 7. Mã trạng thái nghiệp vụ (`status` trong body)

| Giá trị | Ý nghĩa |
|---------|---------|
| `COMPLETED` | Tạo model 3D thành công, `model3dUrl` có giá trị |
| `FAILED` | Tạo model 3D thất bại, xem `errorMessage` |

---

## 8. Ví dụ hiển thị model 3D (frontend)

### Dùng `<model-viewer>` (khuyên dùng, đơn giản nhất)

```html
<script type="module" src="https://ajax.googleapis.com/ajax/libs/model-viewer/3.4.0/model-viewer.min.js"></script>

<button id="btnTextTo3D">Tạo từ văn bản</button>
<button id="btnImageTo3D">Tạo từ ảnh</button>
<input type="file" id="imageInput" accept="image/*" style="display:none;">
<model-viewer id="model3d" src="" auto-rotate camera-controls style="width: 100%; height: 400px; display: none;"></model-viewer>
<div id="msg"></div>

<script>
const BASE_URL = 'https://morphia-3d-be.onrender.com';

async function callApi(endpoint, bodyOrFormData, isFormData = false) {
  const token = localStorage.getItem('token');
  const headers = {
    'Authorization': `Bearer ${token}`,
    'Accept': 'application/json'
  };
  if (!isFormData) {
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(`${BASE_URL}${endpoint}`, {
    method: 'POST',
    headers,
    body: isFormData ? bodyOrFormData : JSON.stringify(bodyOrFormData)
  });

  if (!response.ok) {
    const err = await response.json();
    throw new Error(err.message || `HTTP ${response.status}`);
  }

  return await response.json();
}

document.getElementById('btnTextTo3D').addEventListener('click', async () => {
  try {
    const data = await callApi('/api/ai-text-to-3d', {
      prompt: 'A futuristic 3D chair, minimalist',
      quality: 2
    });

    if (data.status === 'COMPLETED' && data.model3dUrl) {
      const viewer = document.getElementById('model3d');
      viewer.src = data.model3dUrl;
      viewer.style.display = 'block';
      document.getElementById('msg').textContent = `Tạo model 3D thành công! Mã: ${data.jobId}`;
    } else {
      document.getElementById('msg').textContent = 'Lỗi: ' + (data.errorMessage || 'Không xác định');
      document.getElementById('msg').style.color = 'red';
    }
  } catch (err) {
    document.getElementById('msg').textContent = 'Lỗi: ' + err.message;
    document.getElementById('msg').style.color = 'red';
  }
});

document.getElementById('btnImageTo3D').addEventListener('click', async () => {
  const fileInput = document.getElementById('imageInput');
  if (!fileInput.files[0]) {
    fileInput.click();
    return;
  }

  const formData = new FormData();
  formData.append('file', fileInput.files[0]);
  formData.append('data', new Blob([JSON.stringify({
    prompt: 'A 3D model from this image',
    quality: 2
  })], { type: 'application/json' }));

  try {
    const data = await callApi('/api/ai-image-to-3d', formData, true);

    if (data.status === 'COMPLETED' && data.model3dUrl) {
      const viewer = document.getElementById('model3d');
      viewer.src = data.model3dUrl;
      viewer.style.display = 'block';
      document.getElementById('msg').textContent = `Tạo model 3D từ ảnh thành công! Mã: ${data.jobId}`;
    } else {
      document.getElementById('msg').textContent = 'Lỗi: ' + (data.errorMessage || 'Không xác định');
      document.getElementById('msg').style.color = 'red';
    }
  } catch (err) {
    document.getElementById('msg').textContent = 'Lỗi: ' + err.message;
    document.getElementById('msg').style.color = 'red';
  }
});
</script>
```

### Dùng React

```javascript
import { useState } from 'react';

function AIModel3DGenerator() {
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [imageFile, setImageFile] = useState(null);

  const BASE_URL = 'https://morphia-3d-be.onrender.com';
  const token = localStorage.getItem('token');

  const generateFromText = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await fetch(`${BASE_URL}/api/ai-text-to-3d`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          prompt: 'A futuristic 3D chair, minimalist',
          quality: 2
        })
      });

      if (!response.ok) {
        const err = await response.json();
        throw new Error(err.message || `HTTP ${response.status}`);
      }

      const data = await response.json();
      if (data.status === 'FAILED') throw new Error(data.errorMessage || 'Failed');

      setResult(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const generateFromImage = async () => {
    if (!imageFile) return;
    setLoading(true);
    setError(null);
    try {
      const formData = new FormData();
      formData.append('file', imageFile);
      formData.append('data', new Blob([JSON.stringify({
        prompt: 'A 3D model from this image',
        quality: 2
      })], { type: 'application/json' }));

      const response = await fetch(`${BASE_URL}/api/ai-image-to-3d`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`
        },
        body: formData
      });

      if (!response.ok) {
        const err = await response.json();
        throw new Error(err.message || `HTTP ${response.status}`);
      }

      const data = await response.json();
      if (data.status === 'FAILED') throw new Error(data.errorMessage || 'Failed');

      setResult(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <button onClick={generateFromText} disabled={loading}>
        {loading ? 'Đang tạo...' : 'Tạo từ văn bản'}
      </button>

      <input
        type="file"
        accept="image/*"
        onChange={(e) => setImageFile(e.target.files[0])}
      />
      <button onClick={generateFromImage} disabled={loading || !imageFile}>
        {loading ? 'Đang tạo...' : 'Tạo từ ảnh'}
      </button>

      {error && <div style={{ color: 'red' }}>{error}</div>}

      {result && result.model3dUrl && (
        <div>
          <p>Mô hình AI: {result.model}</p>
          <p>Tên model: {result.name}</p>
          <p>Thể loại: {result.category}</p>
          <p>Kích thước: {result.sizeXMm} × {result.sizeYMm} × {result.sizeZMm} mm</p>
          <p>Thời gian: {result.generatedAt}</p>
          <model-viewer
            src={result.model3dUrl}
            auto-rotate
            camera-controls
            style={{ width: '100%', height: '400px' }}
          ></model-viewer>
        </div>
      )}
    </div>
  );
}

export default AIModel3DGenerator;
```

---

## 9. Lưu ý quan trọng

1. **Token:** Luôn gửi header `Authorization: Bearer <token>`. Token lấy từ response của `POST /api/auth/login` (trường `token`).
2. **URL model 3D:** Trường `model3dUrl` chứa URL file model 3D (`.glb`, `.obj`, ...). Dùng trực tiếp để render bằng `<model-viewer>`, `three.js`, `react-three-fiber`.
3. **Multipart (image-to-3D):** Khi gửi `multipart/form-data`, **không** tự set header `Content-Type` (trình duyệt sẽ tự thiết lập `boundary`). Chỉ gán header `Authorization`.
4. **Xử lý lỗi:** Luôn kiểm tra `status` trong body. Nếu `FAILED`, hiển thị `errorMessage` thay vì render model.
5. **Prompt:** Giữ mô tả rõ ràng, ngắn gọn. Ví dụ: "A futuristic 3D chair", "A cute robot toy".
6. **Kích thước ảnh (image-to-3D):** Ảnh upload nên rõ nét, tối rõ bộ mặt/kéo của đối tượng để AI sinh model chính xác hơn.
7. **Lưu vào DB:** Sau khi nhận response, frontend có thể gửi các trường `name`, `slug`, `description`, `category`, `sizeXMm`, `sizeYMm`, `sizeZMm`, `weight`, `modelParts`, `images` tiếp đến endpoint lưu model (`POST /api/ai-models` hoặc tương ứng) để persist vào database.
8. **CORS:** Backend đã cấu hình cho phép các origin phổ biến (localhost:3000, localhost:5173, Vercel...). Nếu frontend của bạn trên domain khác, hãy thông báo để backend thêm vào danh sách cho phép.
9. **Định dạng file:** URL trả về thường là `.glb` (GL Transmission Format) - định dạng chuẩn cho web, tương thích tốt với `<model-viewer>`.

---

## 10. Luồng làm việc khuyến nghị

```
1. Đăng nhập (/api/auth/login) → lưu token vào localStorage/sessionStorage
2. Người dùng chọn loại tạo:
   - Từ văn bản: nhập prompt → gọi POST /api/ai-text-to-3d
   - Từ ảnh: chọn file ảnh → gọi POST /api/ai-image-to-3d (kèm prompt tùy chọn)
3. Backend gọi API AI bên ngoài → nhận URL file model 3D + metadata
4. Trả về { status: 'COMPLETED', model3dUrl: '...', name: '...', category: '...', ... }
5. Frontend gán <model-viewer src="model3dUrl"> để hiển thị model 3D
6. (Tùy chọn) Frontend gửi metadata (name, slug, category, size, parts, images) đến endpoint lưu model để persist vào DB
7. Nếu status === 'FAILED', hiển thị errorMessage
```

---

## 11. Cấu hình backend (tham khảo)

Nếu bạn cần thay đổi endpoint AI hoặc API key, backend cấu hình trong:

```
src/main/resources/application.properties

# Text-to-3D
ai.text-to-3d.api-url=https://api-provider-text3d.com/v1
ai.text-to-3d.api-key=YOUR_TEXT_TO_3D_API_KEY

# Image-to-3D
ai.image-to-3d.api-url=https://api-provider-image3d.com/v1
ai.image-to-3d.api-key=YOUR_IMAGE_TO_3D_API_KEY
```

Sau khi thay đổi, backend cần rebuild và redeploy.

---

> 📄 File này được sinh theo cấu trúc dự án Morphia3D. Nếu có thay đổi API, hãy cập nhật lại tài liệu này.