package com.sky.service;

import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTopNReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import java.time.LocalDate;

public interface ReportService {
    /**
     * 统计营业额
     * @param beginData
     * @param endDate
     * @return
     */
    TurnoverReportVO turnoverStatistics(LocalDate beginData, LocalDate endDate);

    /**
     * 统计用户数据
     * @param beginData
     * @param endDate
     * @return
     */
    UserReportVO userStatistics(LocalDate beginData, LocalDate endDate);

    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    OrderReportVO ordersStatistics(LocalDate begin, LocalDate end);

    /**
     * 查询销量排名topN
     * @param beginDate
     * @param endDate
     * @return
     */
    SalesTopNReportVO salesTopNStatistics(int topN, LocalDate beginDate, LocalDate endDate);
}
