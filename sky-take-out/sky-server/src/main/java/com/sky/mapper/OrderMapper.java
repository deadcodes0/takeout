package com.sky.mapper;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    /**
     * 新增订单
     * @param order
     */
    void insert(Orders order);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 用于替换微信支付更新数据库状态的问题
     * @param orderStatus
     * @param orderPaidStatus
     */
    @Update("update orders set status = #{orderStatus},pay_status = #{orderPaidStatus},checkout_time = #{checkoutTime} " +
            "where number = #{orderNumber}")
    void updateStatus(Integer orderStatus, Integer orderPaidStatus, LocalDateTime checkoutTime, String orderNumber);

    /**
     * 更新订单状态为取消，并记录取消时间
     */
    @Update("UPDATE orders SET status = #{cancelled}, cancel_time = NOW() " +
            "WHERE pay_status = #{unpaid} AND status = #{pending} " +
            "AND TIMESTAMPDIFF(SECOND, order_time, NOW()) > #{second}")
    int cancelTimeout(@Param("second") Integer second,
                      @Param("cancelled") Integer cancelled,
                      @Param("unpaid") Integer unpaid,
                      @Param("pending") Integer pending);

    /**
     * 取消前一天派送中的订单
     * @param completed
     * @param deliveryInProgress
     * @param lastTime
     * @return
     */
    @Update("UPDATE orders SET status = #{completed}, delivery_time = NOW() WHERE status = #{deliveryInProgress} AND estimated_delivery_time < #{lastTime}")
    int completeUnfinishedOrders(Integer completed, Integer deliveryInProgress, LocalDateTime lastTime);


    /**
     * 根据用户id获取订单
     * @param userId
     * @return
     */
    @Select("SELECT * FROM orders WHERE user_id = #{userId}")
    List<Orders> getByUserId(Long userId);

    /**
     * 根据用户id和订单状态查询订单VO（包含评价信息）
     * @param userId
     * @param status
     * @return
     */
    List<OrderVO> getOrderVOByUserIdAndStatus(Long userId, Integer status);

    /**
     * 根据用户id和订单状态查询订单
     * @param userId
     * @param status
     * @return
     */
    List<Orders> getByUserIdAndStatus(Long userId, Integer status);

    /**
     * 根据id查询订单
     * @param orderId
     * @return
     */
    @Select("SELECT * FROM sky_take_out.orders WHERE id = #{orderId}")
    Orders getById(Long orderId);

    /**
     * 根据订单ID查询订单详情（包含明细列表）
     * @param orderId 订单ID
     * @return OrderVO
     */
    OrderVO selectOrderDetailById(@Param("orderId") Long orderId);

    /**
     * 取消订单 （乐观锁）
     * @param id
     * @param oldVersion
     */
    int cancelWithVersion(Long id, Integer oldVersion, Integer status);

    /**
     * 根据订单号获取id
     * @param number
     * @return
     */
    @Select("SELECT id FROM orders WHERE number = #{number}")
    Long getIdByNumber(String number);

    /**
     * 根据多个条件查询 Orders
     * @param queryDTO
     * @return
     */
    List<Orders> getByConditions(OrdersPageQueryDTO queryDTO);

    /**
     * 修改status字段 乐观锁
     * @param id, oldStatus
     */
    @Update("UPDATE sky_take_out.orders SET status = #{newStatus} WHERE id = #{id} AND status = #{oldStatus}")
    int updateStatusByCondition(Long id, Integer oldStatus, Integer newStatus);

    /**
     * 开始配送：更新状态为派送中
     * @param id 订单ID
     * @param oldStatus 当前状态（已接单）
     * @param newStatus 目标状态（派送中）
     * @return 影响行数
     */
    @Update("UPDATE sky_take_out.orders SET status = #{newStatus} WHERE id = #{id} AND status = #{oldStatus}")
    int deliverOrder(@Param("id") Long id, @Param("oldStatus") Integer oldStatus, @Param("newStatus") Integer newStatus);

    /**
     * 根据订单状态和时间范围统计营业额
     * @param status 订单状态
     * @param begin 开始时间
     * @param end 结束时间
     * @return 营业额总和
     */
    Double sumAmountByStatusAndTime(@Param("status") Integer status, @Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);

    /**
     * 根据订单状态和时间范围统计订单数量
     * @param status 订单状态
     * @param begin 开始时间
     * @param end 结束时间
     * @return 订单数量
     */
    Integer countByStatusAndTime(@Param("status") Integer status, @Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);

    /**
     * 根据时间范围统计订单数量
     * @param begin 开始时间
     * @param end 结束时间
     * @return 订单数量
     */
    Integer countByTime(@Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);

    /**
     * 根据订单状态统计订单数量
     * @param status 订单状态
     * @return 订单数量
     */
    Integer countByStatus(@Param("status") Integer status);

    /**
     * 统计所有订单数量
     * @return 订单数量
     */
    Integer countAll();
}
