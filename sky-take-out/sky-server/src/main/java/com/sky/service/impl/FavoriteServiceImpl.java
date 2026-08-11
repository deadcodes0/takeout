package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.FavoriteDTO;
import com.sky.entity.Dish;
import com.sky.entity.Favorite;
import com.sky.entity.Setmeal;
import com.sky.exception.UserNotLoginException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.FavoriteMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.service.FavoriteService;
import com.sky.vo.FavoriteVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    //不存在 dish_id 或 setmeal_id 时，设置为-1 防止数据库 null != null 陷阱
    private static final Long DUPLICATE_VAL = -1L;

    /**
     * 添加收藏
     * @param favoriteDTO
     */
    @Override
    public void addFavorite(FavoriteDTO favoriteDTO) {
        if (favoriteDTO == null) {
            throw new IllegalArgumentException("favoriteDTO为空！");
        }

        Long dishId = favoriteDTO.getDishId();
        Long setmealId = favoriteDTO.getSetmealId();

        if ((dishId == null && setmealId == null) || (dishId != null && setmealId != null)) {
            throw new IllegalArgumentException("dishId 和 setmealId 不能同时为 null 或非 null");
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }

        //检查是否已收藏
        Favorite existingFavorite = favoriteMapper.getByUserIdAndDishId(
            userId,
            dishId != null ? dishId : DUPLICATE_VAL,
            setmealId != null ? setmealId : DUPLICATE_VAL
        );

        if (existingFavorite != null) {
            //已收藏，直接返回
            log.info("用户{}已收藏该商品", userId);
            return;
        }

        //检查菜品或套餐是否存在
        if (dishId != null) {
            Dish dish = dishMapper.getById(dishId);
            if (dish == null) {
                throw new IllegalArgumentException(MessageConstant.DISH_NOT_EXISTS);
            }
            setmealId = DUPLICATE_VAL;
        } else {
            Setmeal setmeal = setmealMapper.getById(setmealId);
            if (setmeal == null) {
                throw new IllegalArgumentException(MessageConstant.SETMEAL_NOT_EXISTS);
            }
            dishId = DUPLICATE_VAL;
        }

        Favorite favorite = Favorite.builder()
                .userId(userId)
                .dishId(dishId)
                .setmealId(setmealId)
                .createTime(LocalDateTime.now())
                .build();

        favoriteMapper.insert(favorite);
        log.info("用户{}收藏商品成功: dishId={}, setmealId={}", userId, dishId, setmealId);
    }

    /**
     * 取消收藏
     * @param favoriteDTO
     */
    @Override
    public void removeFavorite(FavoriteDTO favoriteDTO) {
        if (favoriteDTO == null) {
            throw new IllegalArgumentException("favoriteDTO为空！");
        }

        Long dishId = favoriteDTO.getDishId();
        Long setmealId = favoriteDTO.getSetmealId();

        if ((dishId == null && setmealId == null) || (dishId != null && setmealId != null)) {
            throw new IllegalArgumentException("dishId 和 setmealId 不能同时为 null 或非 null");
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }

        favoriteMapper.delete(
            userId,
            dishId != null ? dishId : DUPLICATE_VAL,
            setmealId != null ? setmealId : DUPLICATE_VAL
        );

        log.info("用户{}取消收藏商品成功: dishId={}, setmealId={}", userId, dishId, setmealId);
    }

    /**
     * 查询收藏列表
     * @return
     */
    @Override
    public List<FavoriteVO> listFavorite() {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }

        List<FavoriteVO> favorites = favoriteMapper.listByUserId(userId);
        return favorites;
    }

    /**
     * 根据id删除收藏
     * @param id
     */
    @Override
    public void removeById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id为空！");
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }

        favoriteMapper.deleteById(id);
        log.info("用户{}删除收藏成功: id={}", userId, id);
    }

    /**
     * 检查是否已收藏
     * @param dishId
     * @param setmealId
     * @return
     */
    @Override
    public Boolean isFavorite(Long dishId, Long setmealId) {
        if ((dishId == null && setmealId == null) || (dishId != null && setmealId != null)) {
            return false;
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return false;
        }

        Favorite favorite = favoriteMapper.getByUserIdAndDishId(
            userId,
            dishId != null ? dishId : DUPLICATE_VAL,
            setmealId != null ? setmealId : DUPLICATE_VAL
        );

        return favorite != null;
    }
}