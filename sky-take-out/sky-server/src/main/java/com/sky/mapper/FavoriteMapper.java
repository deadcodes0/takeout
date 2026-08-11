package com.sky.mapper;

import com.sky.entity.Favorite;
import com.sky.vo.FavoriteVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FavoriteMapper {
    /**
     * 添加收藏
     * @param favorite
     */
    void insert(Favorite favorite);

    /**
     * 根据用户id和菜品id查询收藏记录
     * @param userId
     * @param dishId
     * @param setmealId
     * @return
     */
    Favorite getByUserIdAndDishId(Long userId, Long dishId, Long setmealId);

    /**
     * 根据用户id查询收藏列表
     * @param userId
     * @return
     */
    List<FavoriteVO> listByUserId(Long userId);

    /**
     * 删除收藏
     * @param userId
     * @param dishId
     * @param setmealId
     */
    void delete(Long userId, Long dishId, Long setmealId);

    /**
     * 根据id删除收藏
     * @param id
     */
    void deleteById(Long id);
}