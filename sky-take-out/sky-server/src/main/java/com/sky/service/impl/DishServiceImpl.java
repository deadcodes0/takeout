package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.CacheKeyConstant;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.utils.TransactionSynchronizationUtils;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    private final Integer DEADLINE = 1;

    /**
     * 新增菜品
     * @param dishDTO
     */
    @Transactional
    public void insertWithFlavor(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.insert(dish);
        Long dishId = dish.getId();

        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(flavor -> {
                flavor.setDishId(dishId);
            });
            dishFlavorMapper.insert(flavors);
        }

        //redisTemplate.delete(getCacheKey(dishDTO.getCategoryId()));
        //考虑两种情况
        //1.数据库操作失败 => 数据回滚 => 缓存没有清空  | 既然数据没写入 DB，缓存里的旧数据依然是正确的，没必要删除。
        //2.缓存删除失败 => 抛出异常 => 数据回滚 | 主业务正常执行，但是却因为缓存清空失败回滚了！！！
        //出现第二种情况的原因：清空缓存没有在事务提交后进行
        //但是又出现了一个问题：数据库事务正常，缓存删除失败，缓存是旧的，即缓存不一致
        //所以选择很清楚：
        //要强一致 → 缓存参与事务，但受 Redis 故障影响
        //要高可用 + 最终一致 → 缓存异步删除 + TTL，接受短暂不一致

        //优化：将缓存清空操作和数据库操作解耦
        //将缓存清空放在数据库事务之后
        Long categoryId = dishDTO.getCategoryId();
        if (categoryId != null) {
            TransactionSynchronizationUtils.doAfterCommit(() -> redisTemplate.delete(getCacheKey(categoryId)));
        }
    }

    /**
     * 菜品分页查询
     * @param queryDTO
     * @return
     */
    public PageResult page(DishPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<DishVO> result = dishMapper.pageQuery(queryDTO);

        PageResult pageResult = new PageResult();
        pageResult.setTotal(result.getTotal());
        pageResult.setRecords(result.getResult());
        return pageResult;
    }

    /**
     * 批量删除菜品
     * @param ids
     */
    @Transactional
    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            Dish dish = dishMapper.getById(id);
            if (dish.getStatus() == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }

        List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(ids);
        if (setmealIds != null && !setmealIds.isEmpty()) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }

        //获取菜品分类列表
        //先查后删！！！
        List<Long> categoryIds = dishMapper.getCategoryIdsByIds(ids);

        //批量删除菜品和口味表
        //菜品和口味必须同时删除，要么全成功，要么全失败。
        dishFlavorMapper.deleteBatch(ids);
        dishMapper.deleteBatch(ids);

        //清空缓存表
        TransactionSynchronizationUtils.doAfterCommit(() -> { clearCache(categoryIds); });
    }

    /**
     * 修改菜品
     * @param dishDTO
     */
    @Transactional
    public void updateWithFlavors(DishDTO dishDTO) {
        Long DishId = dishDTO.getId();
        //口味表更新采取先删除后插入的方法
        //删除菜品对应口味表
        dishFlavorMapper.delete(DishId);
        
        //插入菜品对应口味表
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(DishId);
            }
            dishFlavorMapper.insert(flavors);
        }

        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        //更新菜品记录
        dishMapper.update(dish);

        //清空缓存
        TransactionSynchronizationUtils.doAfterCommit(() -> { redisTemplate.delete(getCacheKey(dishDTO.getCategoryId())); });
    }

    /**
     * 根据id查询菜品
     * @param id
     * @return
     */
    public DishVO getWithFlavors(Long id) {
        Dish dish = dishMapper.getById(id);
        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);
        List<DishFlavor> flavors = dishFlavorMapper.getByDishId(dish.getId());
        dishVO.setFlavors(flavors);
        return dishVO;
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    public List<DishVO> listWithFlavors(Long categoryId) {
        //如果存在缓存数据 直接获取
        //key是形如Dish_categoryId的字符串
        String cacheKey = getCacheKey(categoryId);

        List<DishVO> res = (List<DishVO>) redisTemplate.opsForValue().get(cacheKey);
        // 不检查 !res.isEmpty()：
        // 因为数据库可能没有对应记录，此时 res 是 size==0 的 List，
        // 如果只检查非空才返回，就会绕过缓存穿透到数据库。
        // 因此只要缓存值不为 null（包括空列表）就直接返回。
        if (res != null) {
            return res;
        }

        //只有缓存清空时，才查询数据库 此时res == null
        res = dishMapper.getDishVOByCategoryId(categoryId, StatusConstant.ENABLE);
        //防止缓存穿透的空值缓存(查不到数据时 res是一个 size == 0 的List)
        if (res == null) {
            res = new ArrayList<>();
        }
        //设置一个过期时间，防止意外情况，保证缓存一致性
        redisTemplate.opsForValue().set(cacheKey, res, DEADLINE, TimeUnit.MINUTES);
        return res;
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    public List<Dish> listByCategoryId(Long categoryId) {
        Dish conditions = Dish.builder().categoryId(categoryId).status(StatusConstant.ENABLE).build();
        List<Dish> res = dishMapper.getByConditions(conditions);
        return res;
    }

    /**
     * 起售停售菜品
     * @param status
     */
    public void startOrStop(Integer status, Long id) {
        Dish dish = Dish.builder().id(id).status(status).build();
        dishMapper.update(dish);

        //获取分类id
        Dish dish1 = dishMapper.getById(id);
        //清空缓存
        redisTemplate.delete(getCacheKey(dish1.getCategoryId()));
    }

    /**
     * 获取缓存对应的key
     * @param categoryId
     * @return String
     */
    private String getCacheKey(Long categoryId) {
        return CacheKeyConstant.DISH_KEY_PREFIX + categoryId;
    }

    /**
     * 根据分类id列表清空缓存
     * @param categoryIds
     */
    private void clearCache(List<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return;
        }
        //生成缓存key
        List<String> remove = new ArrayList<>();
        categoryIds.forEach(id -> { remove.add(getCacheKey(id)); } );

        //删除缓存
        redisTemplate.delete(remove);
    }
}
