package com.sky.mapper;

import com.sky.entity.Review;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReviewMapper {
    /**
     * 添加评价
     * @param review
     */
    void insert(Review review);

    /**
     * 根据订单id查询评价
     * @param orderId
     * @return
     */
    Review getByOrderId(Long orderId);
}