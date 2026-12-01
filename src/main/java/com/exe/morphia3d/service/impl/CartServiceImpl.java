package com.exe.morphia3d.service.impl;

import com.exe.morphia3d.dto.request.AddToCartRequest;
import com.exe.morphia3d.dto.response.CartItemResponse;
import com.exe.morphia3d.dto.response.CartResponse;
import com.exe.morphia3d.entity.Cart;
import com.exe.morphia3d.entity.CartItem;
import com.exe.morphia3d.entity.Model3d;
import com.exe.morphia3d.entity.PriceEstimation;
import com.exe.morphia3d.entity.User;
import com.exe.morphia3d.repository.CartItemRepository;
import com.exe.morphia3d.repository.CartRepository;
import com.exe.morphia3d.repository.Model3dRepository;
import com.exe.morphia3d.repository.PriceEstimationRepository;
import com.exe.morphia3d.repository.UserRepository;
import com.exe.morphia3d.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final Model3dRepository modelRepository;
    private final PriceEstimationRepository estimationRepository;
    private final UserRepository userRepository;

    @Override
    public CartResponse addToCart(Integer userId, AddToCartRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        Model3d model = modelRepository.findById(request.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Mô hình không tồn tại"));

        PriceEstimation estimate = estimationRepository.findById(request.getEstimateId())
                .orElseThrow(() -> new IllegalArgumentException("Đánh giá giá không tồn tại"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        Optional<CartItem> existingItem = cartItemRepository.findAllByCartId(cart.getId()).stream()
                .filter(item -> item.getModel().getId().equals(request.getModelId())
                        && item.getEstimate().getId().equals(request.getEstimateId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            cartItemRepository.save(item);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setModel(model);
            newItem.setEstimate(estimate);
            newItem.setQuantity(request.getQuantity());
            cartItemRepository.save(newItem);
        }

        return getCart(userId);
    }

    @Override
    public CartResponse getCart(Integer userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        List<CartItem> items = cartItemRepository.findAllByCartId(cart.getId());

        List<CartItemResponse> itemResponses = items.stream()
                .map(item -> CartItemResponse.builder()
                        .id(item.getId())
                        .modelId(item.getModel().getId())
                        .modelName(item.getModel().getName())
                        .modelSlug(item.getModel().getSlug())
                        .totalPrice(item.getEstimate() != null ? item.getEstimate().getTotalPrice() : 0.0)
                        .quantity(item.getQuantity())
                        .addedAt(item.getAddedAt())
                        .build())
                .collect(Collectors.toList());

        Integer totalItems = itemResponses.stream().mapToInt(CartItemResponse::getQuantity).sum();
        Double totalAmount = itemResponses.stream()
                .mapToDouble(item -> item.getTotalPrice() * item.getQuantity())
                .sum();

        return CartResponse.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .items(itemResponses)
                .totalItems(totalItems)
                .totalAmount(totalAmount)
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }

    @Override
    public CartResponse updateCartItemQuantity(Integer userId, Integer cartItemId, Integer quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giỏ hàng"));

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mục trong giỏ hàng"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Mục giỏ hàng không thuộc về người dùng này");
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return getCart(userId);
    }

    @Override
    public void removeFromCart(Integer userId, Integer cartItemId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giỏ hàng"));

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mục trong giỏ hàng"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Mục giỏ hàng không thuộc về người dùng này");
        }

        cartItemRepository.delete(item);
    }

    @Override
    public void clearCart(Integer userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giỏ hàng"));

        cartItemRepository.deleteAllByCartId(cart.getId());
    }
}
