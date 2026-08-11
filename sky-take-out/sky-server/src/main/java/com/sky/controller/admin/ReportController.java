package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTopNReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;


@RestController
@RequestMapping("/admin/report")
@Api(tags = "管理端-统计接口")
@Slf4j
public class ReportController {

    @Autowired
    private ReportService reportService;


    private static final int DEFAULT_TOP_N = 10;
    /**
     * 统计营业额
     * @param begin
     * @param end
     * @return
     */
    @GetMapping("/turnoverStatistics")
    @ApiOperation("统计营业额数据")
    public Result<TurnoverReportVO> turnoverStatistics(@NotBlank(message = "起始时间不能为空") String begin, @NotBlank(message = "截止时间不能为空") String end) {
        TurnoverReportVO res = reportService.turnoverStatistics(LocalDate.parse(begin), LocalDate.parse(end));
        return Result.success(res);
    }

    /**
     * 统计用户数据
     * @param begin
     * @param end
     * @return
     */
    @GetMapping("/userStatistics")
    @ApiOperation("统计用户数据")
    public Result<UserReportVO> userStatistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") @NotNull LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @NotNull LocalDate end) {
        UserReportVO res = reportService.userStatistics(begin, end);
        return Result.success(res);
    }

    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    @GetMapping("/ordersStatistics")
    @ApiOperation("订单统计")
    public Result<OrderReportVO> ordersStatistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") @NotNull LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @NotNull LocalDate end) {
        OrderReportVO res = reportService.ordersStatistics(begin, end);
        return Result.success(res);
    }

    /**
     * 查询销量排名top10
     * @param begin
     * @param end
     * @return
     */
    @GetMapping("/top10")
    @ApiOperation("查询销量排名top10")
    public Result<SalesTopNReportVO> salesTop10Statistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") @NotNull LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @NotNull LocalDate end) {
        SalesTopNReportVO res = reportService.salesTopNStatistics(DEFAULT_TOP_N, begin, end);
        return Result.success(res);
    }
}
