package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    /**
     * 新增分类
     * @param category
     */
    @AutoFill(value = OperationType.INSERT)
    void insert(Category category);

    /**
     * 根据id查询category
     * @param id
     */
    @Select("SELECT * FROM sky_take_out.category WHERE id = #{id}")
    Category getById(Long id);


    /**
     * 更新category
     * @param category
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Category category);

    /**
     * 分页查询category
     * @param queryDTO
     */
    Page<Category> pageQuery(CategoryPageQueryDTO queryDTO);

    /**
     * 根据id删除分类
     * @param id
     */
    @Delete("DELETE FROM sky_take_out.category WHERE id = #{id}")
    void deleteById(Long id);

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    List<Category> selectByType(Integer type);
}
