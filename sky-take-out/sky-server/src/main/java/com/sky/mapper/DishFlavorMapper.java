package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {

    /**
     * 新增口味记录
     * @param flavors
     */

    void insert(List<DishFlavor> flavors);

    /**
     * 删除口味记录
     * @param id
     */
    @Delete("DELETE FROM sky_take_out.dish_flavor WHERE dish_id = #{id}")
    void delete(Long id);

    /**
     * 根据dishId查询口味表
     * @param id
     */
    @Select("SELECT * FROM sky_take_out.dish_flavor WHERE dish_id = #{id}")
    List<DishFlavor> getByDishId(Long id);

    /**
     * 更新菜品口味表
     * @param flavors
     */
    void update(List<DishFlavor> flavors);

    /**
     * 批量删除菜品口味记录
     * @param ids
     */
    void deleteBatch(List<Long> ids);
}
