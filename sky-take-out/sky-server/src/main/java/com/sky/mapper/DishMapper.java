package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {

    /**
     * 新增菜品
     * @param dish
     */
    @AutoFill(OperationType.INSERT)
    void insert(Dish dish);

    /**
     * 菜品分页查询
     * @param queryDTO
     * @return
     */
    Page<DishVO> pageQuery(DishPageQueryDTO queryDTO);

    /**
     * 查询菜品启用禁用状态
     * @param id
     * @return
     */
    @Select("SELECT * FROM sky_take_out.dish WHERE id = #{id}")
    Dish getById(Long id);

    /**
     * 删除菜品数据
     * @param id
     */
    @Delete("DELETE FROM sky_take_out.dish WHERE id = #{id}")
    void delete(Long id);

    /**
     * 修改菜品
     * @param dish
     */
    @AutoFill(OperationType.UPDATE)
    void update(Dish dish);

    /**
     * 根据dish（多个条件）查询菜品
     * @param dish
     * @return
     */
    List<Dish> getByConditions(Dish dish);

    /**
     * 根据CategoryId获取DishVO记录
     * @param categoryId
     * @param status
     * @return DishVo
     */
    List<DishVO> getDishVOByCategoryId(Long categoryId, Integer status);

    /**
     * 批量删除菜品
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 批量获取菜品的分类id
     * @param ids
     * @return
     */
    List<Long> getCategoryIdsByIds(List<Long> ids);

    /**
     * 根据菜品状态统计菜品数量
     * @param status 菜品状态（1启售，0停售）
     * @return 菜品数量
     */
    Integer countByStatus(@Param("status") Integer status);
}
