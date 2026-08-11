package com.sky.controller.user;

import com.sky.dto.FavoriteDTO;
import com.sky.result.Result;
import com.sky.service.FavoriteService;
import com.sky.vo.FavoriteVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/favorite")
@Slf4j
@Api(tags = "C端-收藏接口")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * 添加收藏
     * @param favoriteDTO
     * @return
     */
    @PostMapping("/add")
    @ApiOperation("添加收藏")
    public Result addFavorite(@RequestBody FavoriteDTO favoriteDTO) {
        log.info("添加收藏，商品信息为：{}", favoriteDTO);
        favoriteService.addFavorite(favoriteDTO);
        return Result.success();
    }

    /**
     * 取消收藏
     * @param favoriteDTO
     * @return
     */
    @PostMapping("/remove")
    @ApiOperation("取消收藏")
    public Result removeFavorite(@RequestBody FavoriteDTO favoriteDTO) {
        log.info("取消收藏，商品信息为：{}", favoriteDTO);
        favoriteService.removeFavorite(favoriteDTO);
        return Result.success();
    }

    /**
     * 查看收藏列表
     * @return List<FavoriteVO>
     */
    @GetMapping("/list")
    @ApiOperation("查看收藏列表")
    public Result<List<FavoriteVO>> listFavorite() {
        log.info("查看收藏列表");
        List<FavoriteVO> favoriteList = favoriteService.listFavorite();
        return Result.success(favoriteList);
    }

    /**
     * 根据id删除收藏
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    @ApiOperation("根据id删除收藏")
    public Result removeById(@PathVariable Long id) {
        log.info("根据id删除收藏：{}", id);
        favoriteService.removeById(id);
        return Result.success();
    }

    /**
     * 检查是否已收藏
     * @param dishId
     * @param setmealId
     * @return
     */
    @GetMapping("/check")
    @ApiOperation("检查是否已收藏")
    public Result<Boolean> checkFavorite(
            @RequestParam(required = false) Long dishId,
            @RequestParam(required = false) Long setmealId) {
        log.info("检查是否已收藏：dishId={}, setmealId={}", dishId, setmealId);
        Boolean isFavorite = favoriteService.isFavorite(dishId, setmealId);
        return Result.success(isFavorite);
    }
}