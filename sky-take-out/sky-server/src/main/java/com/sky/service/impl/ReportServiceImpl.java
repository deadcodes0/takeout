package com.sky.service.impl;

import com.sky.dto.DailyTurnoverDTO;
import com.sky.dto.OrderReportDTO;
import com.sky.dto.SalesTopNReportDTO;
import com.sky.dto.UserReportDTO;
import com.sky.entity.Orders;
import com.sky.exception.BusinessException;
import com.sky.mapper.ReportMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTopNReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private static final String SEPARATOR = ",";

    private static final String DEFAULT_DATE_FORMAT = "MM-dd";

    @Autowired
    private ReportMapper reportMapper;
    /**
     * 统计营业额
     * @param beginData
     * @param endDate
     * @return
     */
    public TurnoverReportVO turnoverStatistics(LocalDate beginData, LocalDate endDate) {
        //返回营业额数据列表
        //如果一段时间没有营业额，返回的列表营业额为0，保证前端正常渲染
        List<DailyTurnoverDTO> dailyTurnover = reportMapper.selectTurnoverByDateRange(beginData, endDate, Orders.COMPLETED);
        if (dailyTurnover == null) {
            dailyTurnover = Collections.emptyList();
        }

        Map<LocalDate, BigDecimal> turnoverMap = dailyTurnover.stream().collect(Collectors.toMap(
                DailyTurnoverDTO::getDate,
                DailyTurnoverDTO::getTurnover
        ));

        //生成从beginData到endDate连续的日期
        List<LocalDate> allDates = beginData.datesUntil(endDate.plusDays(1)).collect(Collectors.toList());

        //组装TurnoverReportVO对象
        TurnoverReportVO res = new TurnoverReportVO();
        StringBuilder dateList = new StringBuilder();
        StringBuilder turnoverList = new StringBuilder();

        //总天数
        int allDay = allDates.size();
        for (int i = 0; i < allDay; i++) {
            LocalDate date = allDates.get(i);
            //填充日期列表字段
            dateList.append(date.format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT)));
            //如果对应日期没有销售额 设置为0
            turnoverList.append(turnoverMap.getOrDefault(date, BigDecimal.valueOf(0)));
            //分隔符
            if (i != allDay - 1) {
                dateList.append(SEPARATOR);
                turnoverList.append(SEPARATOR);
            }
        }
        res.setDateList(dateList.toString());
        res.setTurnoverList(turnoverList.toString());
        return res;
    }

    /**
     * 统计用户数据
     * @param beginDate
     * @param endDate
     * @return
     */
    public UserReportVO userStatistics(LocalDate beginDate, LocalDate endDate) {
        if (beginDate.isAfter(endDate)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
        List<UserReportDTO> userReport = reportMapper.selectUserByDateRange(beginDate, endDate);
        if (userReport == null) {
            //防御性编程
            userReport = Collections.emptyList();
        }

        //生成连续的日期
        List<LocalDate> dates = beginDate.datesUntil(endDate.plusDays(1)).collect(Collectors.toList());

        Map<LocalDate, Long> newUserMap = userReport.stream().collect(Collectors.toMap(
                UserReportDTO::getDate,
                UserReportDTO::getNewUser
        ));

        //组装UserReportVO对象
        UserReportVO res = new UserReportVO();

        StringBuilder dateList = new StringBuilder();
        StringBuilder newUserList = new StringBuilder();
        StringBuilder totalUserList = new StringBuilder();
        //截止beginData（不包括） 总用户数
        Long totalUser = Optional.ofNullable(reportMapper.selectTotalUserBeforeDate(beginDate)).orElse(0L);
        int allDays = dates.size();
        for (int i = 0; i < allDays; i++) {
            dateList.append(dates.get(i).format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT)));
            //如果当前日期有数据就更新
            Long newUser = newUserMap.getOrDefault(dates.get(i), 0L);
            totalUser += newUser;

            newUserList.append(newUser);
            totalUserList.append(totalUser);

            if (i != allDays - 1) {
                dateList.append(SEPARATOR);
                newUserList.append(SEPARATOR);
                totalUserList.append(SEPARATOR);
            }
        }
        res.setDateList(dateList.toString());
        res.setNewUserList(newUserList.toString());
        res.setTotalUserList(totalUserList.toString());

        return res;
    }

    /**
     * 订单统计
     * @param beginDate
     * @param endDate
     * @return
     */
    public OrderReportVO ordersStatistics(LocalDate beginDate, LocalDate endDate) {
        if (beginDate.isAfter(endDate)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }

        //获取订单统计数据
        List<OrderReportDTO> orderReports = reportMapper.selectOrdersByDateRange(beginDate, endDate.plusDays(1), Orders.COMPLETED);
        Map<LocalDate, OrderReportDTO> orderReportMap = orderReports.stream().collect(Collectors.toMap(
                OrderReportDTO::getDate,
                Function.identity()
        ));

        //生成连续的日期
        //Java：beginDate.datesUntil(endDate) 生成 [beginDate, endDate) 区间，不包含 endDate。
        List<LocalDate> dates = beginDate.datesUntil(endDate.plusDays(1)).collect(Collectors.toList());

        StringBuilder dateList = new StringBuilder();
        StringBuilder orderCountList = new StringBuilder();
        StringBuilder validOrderCountList = new StringBuilder();

//        使用基本类型 int 累加，避免装箱拆箱
        int orderSum, validOrderSum;
        orderSum = validOrderSum = 0;

        int allDays = dates.size();
        for (int i = 0; i < allDays; i++) {
            dateList.append(dates.get(i).format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT)));

            OrderReportDTO dto = orderReportMap.getOrDefault(dates.get(i), null);
            if (dto != null) {
                orderSum += dto.getOrderCount();
                orderCountList.append(dto.getOrderCount());
                validOrderSum += dto.getValidOrderCount();
                validOrderCountList.append(dto.getValidOrderCount());
            } else {
                orderCountList.append(0);
                validOrderCountList.append(0);
            }

            if (i != allDays - 1) {
                dateList.append(SEPARATOR);
                orderCountList.append(SEPARATOR);
                validOrderCountList.append(SEPARATOR);
            }
        }

        return OrderReportVO.builder()
                .dateList(dateList.toString())
                .orderCountList(orderCountList.toString())
                .validOrderCountList(validOrderCountList.toString())
                .totalOrderCount(orderSum)
                .validOrderCount(validOrderSum)
                .orderCompletionRate(orderSum == 0 ? 0 : (double)validOrderSum / orderSum)
                .build();
    }

    /**
     * 查询销量排名topN
     * @param beginDate
     * @param endDate
     * @return
     */
    public SalesTopNReportVO salesTopNStatistics(int topN, LocalDate beginDate, LocalDate endDate) {
        if (beginDate.isAfter(endDate)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
        List<SalesTopNReportDTO> salesTopN  = reportMapper.selectSalesTopN(topN, Orders.COMPLETED, beginDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());

        //组装SalesTopNReportVO对象
        StringBuilder nameList = new StringBuilder();
        StringBuilder numberList = new StringBuilder();

        for (int i = 0; i < salesTopN.size(); i++) {
            nameList.append(salesTopN.get(i).getName());
            numberList.append(salesTopN.get(i).getNumber());
            if (i != salesTopN.size() - 1) {
                nameList.append(SEPARATOR);
                numberList.append(SEPARATOR);
            }
        }

        return SalesTopNReportVO.builder()
                .nameList(nameList.toString())
                .numberList(numberList.toString())
                .build();
    }

}
