package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SetmealMapper {

    /**
     * 新增套餐
     * @param setmeal
     */
    @AutoFill(OperationType.INSERT)
    void insert(Setmeal setmeal);

    /**
     * 分页查询套餐
     * @param queryDTO
     * @return
     */
    Page<Setmeal> pageQuery(SetmealPageQueryDTO queryDTO);

    /**
     * 更新setmeal记录
     * @param setmeal
     */
    @AutoFill(OperationType.UPDATE)
    void update(Setmeal setmeal);

    /**
     * 根据id查询套餐
     * @param id
     * @return Setmeal
     */
    @Select("SELECT * FROM sky_take_out.setmeal WHERE id = #{id}")
    Setmeal getById(Long id);

    /**
     * 根据id删除套餐
     * @param id
     */
    @Delete("DELETE FROM sky_take_out.setmeal WHERE id = #{id}")
    void deleteById(Long id);

    /**
     * 根据categoryId查询套餐
     * @param categoryId
     */
    @Select("SELECT * FROM sky_take_out.setmeal WHERE category_id = #{categoryId} AND status = 1")
    List<Setmeal> getByCategoryId(Long categoryId);

    /**
     * 根据套餐id查询包含的菜品
     * @param setmealId
     */
    @Select("SELECT sd.name, sd.copies, d.image, d.description\n" +
            "FROM setmeal_dish sd LEFT JOIN dish d ON sd.dish_id = d.id " +
            "WHERE sd.setmeal_id = #{setmealId} AND d.status = 1;")
    List<DishItemVO> getDishItemBySetmealId(Long setmealId);

    /**
     * 根据套餐状态统计套餐数量
     * @param status 套餐状态（1启售，0停售）
     * @return 套餐数量
     */
    Integer countByStatus(@Param("status") Integer status);
}
