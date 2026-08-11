package com.sky.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.mapper.CategoryMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 启用禁用分类
     * @param status
     * @param id
     */
    public void startOrStop(Integer status, Long id) {
        Category category = Category.builder().status(status).id(id).build();
        categoryMapper.update(category);
    }

    /**
     * 新增分类
     * @param categoryDTO
     */
    public void insert(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);

        category.setStatus(1);

        categoryMapper.insert(category);
    }

    /**
     * 根据id查询category
     * @param id
     */
    public Category getById(Long id) {
        return categoryMapper.getById(id);
    }

    /**
     * 分页查询category
     * @param queryDTO
     * @return
     */
    public PageResult pageQuery(CategoryPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<Category> categories = categoryMapper.pageQuery(queryDTO);

        PageResult pageResult = new PageResult();
        pageResult.setTotal(categories.getTotal());
        pageResult.setRecords(categories.getResult());
        return pageResult;
    }

    /**
     * 根据id删除分类
     * @param id
     */
    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }

    /**
     * 更新分类
     * @param categoryDTO
     */
    public void update(CategoryDTO categoryDTO) {
        Category category = new Category();

        BeanUtils.copyProperties(categoryDTO, category);

        categoryMapper.update(category);
    }

    /**
     * 根据类型查询分类
     *
     * @param type
     * @return
     */
    public List<Category> list(Integer type) {
        return categoryMapper.selectByType(type);
    }
}
