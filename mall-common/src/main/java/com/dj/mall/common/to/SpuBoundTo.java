package com.dj.mall.common.to;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Deng HongWei
 * @version 1.0
 * @date 2023/12/3
 */
@Data
public class SpuBoundTo {

    private Long spuId;
    private BigDecimal buyBounds;
    private BigDecimal growBounds;
}
