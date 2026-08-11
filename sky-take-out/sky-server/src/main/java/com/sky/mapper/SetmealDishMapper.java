package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealDishMapper {

    /**
     * 根据菜品id查询对应的套餐
     * @param dishIds
     * @return
     */
    List<Long> getSetmealIdsByDishIds(List<Long> dishIds);

    /**
     * 批量插入setmealDishe
     * @param setmealDishes
     */
    void insertBatch(List<SetmealDish> setmealDishes);

    /**
     * 根据setmeal_id查询套餐对应的菜品
     * @param id
     * @return
     */
    @Select("SELECT * FROM sky_take_out.setmeal_dish WHERE setmeal_id = #{id}")
    List<SetmealDish> getBySetmealId(Long id);

    /**
     * 根据setmeal_id删除对应菜品
     * @param id
     */
    @Delete("DELETE FROM sky_take_out.setmeal_dish WHERE setmeal_id = #{id}")
    void deleteBySetmealId(Long id);
}
