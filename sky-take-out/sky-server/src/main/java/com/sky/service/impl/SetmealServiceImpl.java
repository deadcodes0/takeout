package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.CacheKeyConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SetmealServiceImpl implements SetmealService {

    @Autowired
    private SetmealMapper setmealMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;
    /**
     * 新增套餐
     * @param setmealDTO
     */
    @Transactional
    @CacheEvict(cacheNames = CacheKeyConstant.SETMEAL_KEY_PREFIX, key = "#setmealDTO.categoryId")
    public void insertSetMeal(SetmealDTO setmealDTO) {
        //插入setmeal记录
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        setmealMapper.insert(setmeal);

        //批量插入SetmealDish记录
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        //设置setmealDish的setmealId
        setmealDishes.forEach(setmealDish -> setmealDish.setSetmealId(setmeal.getId()));
        setmealDishMapper.insertBatch(setmealDishes);
    }

    /**
     * 套餐分页查询
     * @param queryDTO
     * @return
     */
    public PageResult pageQuery(SetmealPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<Setmeal> setmeals = setmealMapper.pageQuery(queryDTO);

        PageResult pageResult = new PageResult();
        pageResult.setTotal(setmeals.getTotal());
        pageResult.setRecords(setmeals.getResult());
        return pageResult;
    }

    /**
     * 套餐起售停售
     * @param status
     */
    @CacheEvict(cacheNames = CacheKeyConstant.SETMEAL_KEY_PREFIX, allEntries = true)
    public void startOrStop(Integer status, Long id) {
        Setmeal setmeal = Setmeal.builder().status(status).id(id).build();
        setmealMapper.update(setmeal);
    }

    /**
     * 套餐更新
     * @param setmealDTO
     */
    @Transactional
    @CacheEvict(cacheNames = CacheKeyConstant.SETMEAL_KEY_PREFIX, key = "#setmealDTO.categoryId")
    public void update(SetmealDTO setmealDTO) {
        //先删除原有套餐中的菜品，再插入修改后的菜品
        setmealDishMapper.deleteBySetmealId(setmealDTO.getId());
        setmealDishMapper.insertBatch(setmealDTO.getSetmealDishes());

        //更新setmeal表
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        setmealMapper.update(setmeal);
    }

    /**
     * 根据id查询套餐和对应的菜品
     * @param id
     * @return SetmealVO
     */
    public SetmealVO getByIdWithSetmealDish(Long id) {
        //查询套餐
        Setmeal setmeal = setmealMapper.getById(id);
        //查询对应的菜品
        List<SetmealDish> setmealDishes = setmealDishMapper.getBySetmealId(id);
        //给对象赋值
        SetmealVO res = new SetmealVO();
        BeanUtils.copyProperties(setmeal, res);
        res.setSetmealDishes(setmealDishes);
        return res;
    }

    /**
     * 批量删除套餐
     * @param ids
     */
    @Transactional
    @CacheEvict(cacheNames = {
            CacheKeyConstant.SETMEAL_KEY_PREFIX,
            CacheKeyConstant.DishItemVO_KEY_PREFIX
    }, allEntries = true)
    public void deleteBatch(List<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            //删除套餐包含的菜品
            setmealDishMapper.deleteBySetmealId(id);
            //删除套餐
            setmealMapper.deleteById(id);
        }
    }

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    @Cacheable(cacheNames = CacheKeyConstant.SETMEAL_KEY_PREFIX, key = "#categoryId")
    public List<Setmeal> getByCategoryId(Long categoryId) {
        List<Setmeal> res = setmealMapper.getByCategoryId(categoryId);
        return res;
    }

    /**
     * 根据套餐id查询菜品选项
     * @param setmealId
     * @return List<DishItemVO>
     */
    @Cacheable(cacheNames = CacheKeyConstant.DishItemVO_KEY_PREFIX, key = "#setmealId")
    public List<DishItemVO> getDishItemBySetmealId(Long setmealId) {
        List<DishItemVO> res = setmealMapper.getDishItemBySetmealId(setmealId);
        return res;
    }
}
