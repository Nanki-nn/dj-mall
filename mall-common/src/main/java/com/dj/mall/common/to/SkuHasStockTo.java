package com.dj.mall.common.to;

import lombok.Data;

/**
 * @author Deng HongWei
 * @version 1.0
 * @date 2023/12/15
 */
@Data
public class SkuHasStockTo {
    private Long skuId;
    private Boolean hasStock;
}

