package com.exe.morphia3d.service;

import com.exe.morphia3d.dto.request.AddToCartRequest;
import com.exe.morphia3d.dto.request.UpdateCartItemRequest;
import com.exe.morphia3d.dto.response.CartResponse;

public interface CartService {

    /**
     * Thêm sản phẩm vào giỏ hàng của người dùng hiện tại.
     * Nếu sản phẩm đã tồn tại trong giỏ, cập nhật số lượng.
     *
     * @param userId ID người dùng
     * @param request yêu cầu thêm vào giỏ
     * @return CartResponse sau khi thêm
     */
    CartResponse addToCart(Integer userId, AddToCartRequest request);

    /**
     * Lấy giỏ hàng hiện tại của người dùng.
     *
     * @param userId ID người dùng
     * @return CartResponse
     */
    CartResponse getCart(Integer userId);

    /**
     * Cập nhật số lượng một mục trong giỏ hàng.
     *
     * @param userId ID người dùng
     * @param cartItemId ID mục giỏ hàng
     * @param quantity Số lượng mới (tối thiểu 1)
     * @return CartResponse sau khi cập nhật
     */
    CartResponse updateCartItemQuantity(Integer userId, Integer cartItemId, Integer quantity);

    /**
     * Xóa một mục khỏi giỏ hàng.
     *
     * @param userId ID người dùng
     * @param cartItemId ID mục giỏ hàng cần xóa
     */
    void removeFromCart(Integer userId, Integer cartItemId);

    /**
     * Xóa toàn bộ giỏ hàng của người dùng.
     *
     * @param userId ID người dùng
     */
    void clearCart(Integer userId);
}
