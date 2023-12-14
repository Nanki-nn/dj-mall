package com.dj.mall.search.controller;

import com.dj.mall.common.exception.BizCodeEnum;
import com.dj.mall.common.to.es.SpuUpTo;
import com.dj.mall.common.utils.R;
import com.dj.mall.search.service.ProductSaveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

/**
 * @author Deng HongWei
 * @version 1.0
 * @date 2023/12/15
 */
@RequestMapping("/search/save")
@RestController
@Slf4j
public class ProductSaveController {
    @Autowired
    ProductSaveService productSaveService;

    /**
     * 保存商品信息
     */
    @PostMapping("/product")
    public R productStatusUp(@RequestBody List<SpuUpTo> spuUpTo){
        boolean b=false;
        try {
            b = productSaveService.productStatusUp(spuUpTo);
        } catch (IOException e) {
            log.error("ProductSaveController商品上架错误：{}",e);
            return R.error(BizCodeEnum.PRODUCT_UP_EXCEPTION.getCode(),BizCodeEnum.PRODUCT_UP_EXCEPTION.getMsg());
        }
        if (!b){
            return R.ok();
        }else {
            return R.error(BizCodeEnum.PRODUCT_UP_EXCEPTION.getCode(),BizCodeEnum.PRODUCT_UP_EXCEPTION.getMsg());
        }
    }
}