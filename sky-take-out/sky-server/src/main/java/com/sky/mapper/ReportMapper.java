package com.sky.mapper;

import com.sky.dto.DailyTurnoverDTO;
import com.sky.dto.OrderReportDTO;
import com.sky.dto.SalesTopNReportDTO;
import com.sky.dto.UserReportDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReportMapper {
    /**
     * 根据日期范围查询营业额
     * @param beginDate
     * @param endDate
     * @param status
     * @return
     */
    List<DailyTurnoverDTO> selectTurnoverByDateRange(LocalDate beginDate, LocalDate endDate, Integer status);

    /**
     * 统计用户数据
     * @param beginDate
     * @param endDate
     * @return
     */
    List<UserReportDTO> selectUserByDateRange(LocalDate beginDate, LocalDate endDate);

    /**
     * 获取endTime之前的所有用户数
     * @param endTime
     * @return
     */
    @Select("SELECT COUNT(*) FROM user WHERE create_time < #{endTime}")
    Long selectTotalUserBeforeDate(LocalDate endTime);

    /**
     * 订单统计
     * @param beginDate
     * @param endDatePlusOne
     * @param status
     * @return
     */
    List<OrderReportDTO> selectOrdersByDateRange(LocalDate beginDate, LocalDate endDatePlusOne, Integer status);

    /**
     * 查询销量前n名
     * @param n
     * @param status
     * @return
     */
    List<SalesTopNReportDTO> selectSalesTopN(int n, Integer status, LocalDateTime beginDate, LocalDateTime endDatePlusOne);
}
