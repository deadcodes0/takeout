package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface ShoppingCartMapper {
    /**
     * 添加或更新购物车记录
     * @param shoppingCart
     */
    void insertOrUpdate(ShoppingCart shoppingCart);

    /**
     * 根据用户id查询购物车记录
     * @param userId
     * @return
     */
    List<ShoppingCart> listByUserId(Long userId);

    /**
     * 根据用户id删除购物车记录
     * @param userId
     */
    @Delete("DELETE FROM sky_take_out.shopping_cart WHERE user_id = #{userId}")
    void deleteByUserId(Long userId);

    /**
     * 获取套餐或菜品的数量
     * @param userId
     * @param dishId
     * @param setmealId
     * @return
     */
    Long getNumber(Long userId, Long dishId, Long setmealId, String dishFlavor);

    /**
     * 更新菜品或套餐信息
     * @param userId
     * @param dishId
     * @param setmealId
     */
    void updateNumber(Long userId, Long dishId, Long setmealId);

    /**
     * 删除一条记录
     * @param userId
     * @param dishId
     * @param setmealId
     */
    void deleteOne(Long userId, Long dishId, Long setmealId);

    /**
     * 批量插入购物车
     * @param shoppingCarts
     */
    void insertBatch(List<ShoppingCart> shoppingCarts);
}
