package com.dj.mall.product.vo;

import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 *规格参数
 */
@ToString
@Data
public class SpuItemAttrGroupVo {
    private String groupName;
    private List<Attr> attrs;
}
