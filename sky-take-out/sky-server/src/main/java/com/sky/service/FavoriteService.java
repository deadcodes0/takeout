package com.sky.service;

import com.sky.dto.FavoriteDTO;
import com.sky.vo.FavoriteVO;

import java.util.List;

public interface FavoriteService {

    /**
     * 添加收藏
     * @param favoriteDTO
     */
    void addFavorite(FavoriteDTO favoriteDTO);

    /**
     * 取消收藏
     * @param favoriteDTO
     */
    void removeFavorite(FavoriteDTO favoriteDTO);

    /**
     * 查询收藏列表
     * @return List<FavoriteVO>
     */
    List<FavoriteVO> listFavorite();

    /**
     * 根据id删除收藏
     * @param id
     */
    void removeById(Long id);

    /**
     * 检查是否已收藏
     * @param dishId
     * @param setmealId
     * @return
     */
    Boolean isFavorite(Long dishId, Long setmealId);
}