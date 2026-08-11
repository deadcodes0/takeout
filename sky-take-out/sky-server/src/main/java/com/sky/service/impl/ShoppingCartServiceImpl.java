package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.*;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.exception.UserNotLoginException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import com.sky.utils.UserInfoUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Service
@Slf4j
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    private static final String NONE_FLAVOR = "";

    private static final Integer DEFAULT_NUMBER = 1;

    //不存在 dish_id 或 setmeal_id 时，设置为-1 防止数据库 null != null 陷阱
    private static final Long DUPLICATE_VAL = -1L;
    /**
     * 将商品添加到购物车
     * @param shoppingCartDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void addToCart(ShoppingCartDTO shoppingCartDTO) {
        if (shoppingCartDTO == null) {
            throw new ShoppingCartBusinessException ("shoppingCartDTO为空！");
        }

        Long dishId = shoppingCartDTO.getDishId();
        Long setmealId = shoppingCartDTO.getSetmealId();

        if ((dishId == null && setmealId == null) || (dishId != null && setmealId != null)) {
            throw new ShoppingCartBusinessException("dishId 和 setmealId 不能同时为 null 或非 null");
        }

        ShoppingCart shoppingCart;
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }
        String dishFlavor = Objects.toString(shoppingCartDTO.getDishFlavor(), NONE_FLAVOR);

        //用户添加的是菜品
        Dish dish = null;
        if (dishId != null) {
            dish = dishMapper.getById(dishId);
        }

        //用户添加的是套餐
        Setmeal setmeal = null;
        if (setmealId != null) {
            setmeal = setmealMapper.getById(setmealId);
        }

        if (dish == null && setmeal == null) {
            //dish_id不为空 但是 dish 为空 说明dish已经不存在 套餐同理
            throw new ShoppingCartBusinessException(dishId == null ?
                    MessageConstant.SETMEAL_NOT_EXISTS : MessageConstant.DISH_NOT_EXISTS);
        }

        String name, image;
        if (dish != null) {
            if (Objects.equals(dish.getStatus(), StatusConstant.DISABLE)) {
                throw new ShoppingCartBusinessException(MessageConstant.DISH_NOT_SALE);
            }
            name = dish.getName();
            image = dish.getImage();
            //不存在 dish_id 或 setmeal_id 时，设置为 -1 防止数据库 null != null 陷阱
            setmealId = DUPLICATE_VAL;
        } else {
            if (Objects.equals(setmeal.getStatus(), StatusConstant.DISABLE)) {
                throw new ShoppingCartBusinessException(MessageConstant.SETMEAL_NOT_SALE);
            }
            name = setmeal.getName();
            image = setmeal.getImage();
            //不存在 dish_id 或 setmeal_id 时，设置为-1 防止数据库 null != null 陷阱
            dishId = DUPLICATE_VAL;
        }

        log.info("用户{}加入购物车: name={}, dishFlavor={}", userId, name, dishFlavor);
        shoppingCart = ShoppingCart
            .builder()
            .name(name)
            .image(image)
            .userId(userId)
            .dishId(dishId)
            .setmealId(setmealId)
            .dishFlavor(dishFlavor)
            .number(DEFAULT_NUMBER)
            .createTime(null) //创建时间交给数据库设置
            .build();
        //number交给数据库更新 防止并发访问问题
        shoppingCartMapper.insertOrUpdate(shoppingCart);
    }

    /**
     * 查看购物车
     * @return
     */
    public List<ShoppingCart> listCart() {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }
        List<ShoppingCart> shoppingCarts = shoppingCartMapper.listByUserId(userId);
        return shoppingCarts;
    }

    /**
     * 清空购物车
     */
    public void clearCart() {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }
        shoppingCartMapper.deleteByUserId(userId);
    }

    /**
     * 删除购物车的一个商品
     * @param shoppingCartDTO
     */
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        if (shoppingCartDTO == null) {
            throw new ShoppingCartBusinessException ("shoppingCartDTO为空！");
        }

        Long dishId = shoppingCartDTO.getDishId();
        Long setmealId = shoppingCartDTO.getSetmealId();

        if (dishId == null && setmealId == null || dishId != null && setmealId != null) {
            throw new ShoppingCartBusinessException("dishId 和 setmealId 不能同时为 null 或非 null");
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }
        String dishFlavor = Objects.toString(shoppingCartDTO.getDishFlavor(), "");

        //查询数量
        Long number = shoppingCartMapper.getNumber(userId, dishId, setmealId, dishFlavor);
        if (number == null) {
            throw new ShoppingCartBusinessException(MessageConstant.COMMODITY_NOT_EXISTS);
        }
        if (number > DEFAULT_NUMBER) {
            //减少
            shoppingCartMapper.updateNumber(userId, dishId, setmealId);
        } else {
            //删除
            shoppingCartMapper.deleteOne(userId, dishId, setmealId);
        }
    }

    /**
     * 将商品批量添加到购物车 用于用户再来一单
     * @param
     */
    public void batchToCart(Long orderId) {
        List<OrderDetail> details = orderDetailMapper.getByOrderId(orderId);
        if (details == null || details.isEmpty()) {
            throw new ShoppingCartBusinessException("找不到订单明细");
        }

        List<ShoppingCart> shoppingCarts = new ArrayList<>();
        details.forEach(detail -> { shoppingCarts.add(fillCart(detail)); } );
        shoppingCartMapper.insertBatch(shoppingCarts);
    }

    public ShoppingCart fillCart(OrderDetail orderDetail) {
        if (orderDetail == null) {
            return null;
        }
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();
        String dishFlavor = Objects.toString(orderDetail.getDishFlavor(), NONE_FLAVOR);
        return ShoppingCart
                .builder()
                .name(orderDetail.getName())
                .image(orderDetail.getImage())
                .userId(userId)
                .dishId(orderDetail.getDishId())
                .setmealId(orderDetail.getSetmealId())
                .dishFlavor(dishFlavor)
                .number(orderDetail.getNumber())
                .createTime(null) //创建时间交给数据库设置
                .build();
    }
}
