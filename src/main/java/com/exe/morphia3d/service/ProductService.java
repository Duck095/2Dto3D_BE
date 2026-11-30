package com.exe.morphia3d.service;

import com.exe.morphia3d.dto.response.PageDTO;
import com.exe.morphia3d.dto.response.ModelResponse;

public interface ProductService {
    PageDTO<ModelResponse> getProducts(int page, int size, String query, String category, String sort);
    ModelResponse getProduct(Integer id);
}
