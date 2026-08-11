package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService {

    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    void addToCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 查看购物车
     * @return List<ShoppingCart>
     */
    List<ShoppingCart> listCart();

    /**
     * 清空购物车
     */
    void clearCart();

    /**
     * 删除购物车的一个商品
     * @param shoppingCartDTO
     */
    void sub(ShoppingCartDTO shoppingCartDTO);

    /**
     * 将商品批量添加到购物车 用于用户再来一单
     * @param
     */
    void batchToCart(Long orderId);
}
