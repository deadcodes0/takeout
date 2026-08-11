package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetmealService {


    /**
     * 新增套餐
     * @param setmealDTO
     */
    void insertSetMeal(SetmealDTO setmealDTO);

    /**
     * 分页查询套餐
     * @param queryDTO
     * @return
     */
    PageResult pageQuery(SetmealPageQueryDTO queryDTO);

    /**
     * 套餐起售停售
     * @param status
     */
    void startOrStop(Integer status, Long id);

    /**
     * 修改套餐
     * @param setmealDTO
     */
    void update(SetmealDTO setmealDTO);

    /**
     * 根据id查询套餐和对应的菜品
     * @param id
     * @return SetmealVO
     */
    SetmealVO getByIdWithSetmealDish(Long id);

    /**
     * 批量删除套餐
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    List<Setmeal> getByCategoryId(Long categoryId);

    /**
     * 根据套餐id查询菜品选项
     * @param setmealId
     * @return List<DishItemVO>
     */
    List<DishItemVO> getDishItemBySetmealId(Long setmealId);
}
