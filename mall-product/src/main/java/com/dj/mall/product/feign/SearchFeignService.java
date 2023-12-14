package com.dj.mall.product.feign;

import com.dj.mall.common.to.es.SpuUpTo;
import com.dj.mall.common.utils.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author Deng HongWei
 * @version 1.0
 * @date 2023/12/15
 */
@FeignClient("mall-search")
public interface SearchFeignService {
    /**
     * 保存商品信息
     */
    @PostMapping("//search/save/product")
    R productStatusUp(@RequestBody List<SpuUpTo> spuUpTo);
}

