package com.dj.mall.product.vo;

import lombok.Data;

/**
 * 销售属性值集
 */
@Data
public class AttrValueAndWithSkuIdVo {
    // 属性值
    private String attrValue;
    // 属性编号，属性名，属性值对应的所有skuId
    private String skuIds;
}
