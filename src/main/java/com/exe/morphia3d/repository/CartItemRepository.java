package com.exe.morphia3d.repository;

import com.exe.morphia3d.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    List<CartItem> findAllByCartId(Integer cartId);

    @Modifying
    @Transactional
    @Query("DELETE FROM CartItem item WHERE item.cart.id = :cartId")
    void deleteAllByCartId(Integer cartId);
}
