package com.dj.mall.product.vo;

import lombok.Data;

/**
 * @author Deng HongWei
 * @version 1.0
 * @date 2023/11/28
 */
@Data
public class AttrRespVo extends AttrVo {
    private String catelogName;
    private String groupName;
    private Long[] catelogPath;
}