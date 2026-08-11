package com.sky.mapper;

import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderDetailMapper {
    /**
     * 批量插入OrderDetail
     * @param orderDetailList
     */
    void insertBatch(List<OrderDetail> orderDetailList);

    /**
     * 获取订单明细
     * @param orders
     * @return
     */
    List<OrderDetail> getByOrders(List<Orders> orders);

    /**
     * 获取订单明细（OrderVO版本）
     * @param orderVOs
     * @return
     */
    List<OrderDetail> getByOrderVOs(List<OrderVO> orderVOs);

    /**
     * 根据订单id获取订单明细
     * @param orderId
     * @return
     */
    @Select("SELECT * FROM sky_take_out.order_detail WHERE order_id = #{orderId}")
    List<OrderDetail> getByOrderId(Long orderId);
}
