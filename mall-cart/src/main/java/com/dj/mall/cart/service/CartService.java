package com.dj.mall.cart.service;

import com.dj.mall.cart.vo.Cart;
import com.dj.mall.cart.vo.CartItem;

import java.util.concurrent.ExecutionException;


public interface CartService {
    /**
     * 添加购物车
     */
    CartItem addToCart(Long skuId, Integer num) throws ExecutionException, InterruptedException;

    /**
     * 获取购物车某个购物项
     */
    CartItem getCartItem(Long skuId);

    /**
     * 获取整个购物车
     */
    Cart getCart() throws ExecutionException, InterruptedException;

    /**
     * 清空购物车数据
     */
    void clearCart(String cartKey);

    /**
     * 勾选购物项
     */
    void checkItem(Long skuId, Integer check);

    /**
     * 修改购物项数量
     */
    void countItem(Long skuId, Integer num);

    /**
     * 删除购物项
     */
    void deleteItem(Long skuId);
}
