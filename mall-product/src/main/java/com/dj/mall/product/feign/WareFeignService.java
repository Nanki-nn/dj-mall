package com.dj.mall.product.feign;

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
@FeignClient(name = "mall-ware")
public interface WareFeignService {
    /**
     * 商品上架远程调用：通过skuId列表获取sku对应的库存信息
     */
    @PostMapping("/ware/waresku/getSkusWareInfoBySkuIds")
    R getSkusWareInfoBySkuIds(@RequestBody List<Long> skuIds);
}

