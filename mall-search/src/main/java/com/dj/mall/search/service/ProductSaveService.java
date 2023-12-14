package com.dj.mall.search.service;


import com.dj.mall.common.to.es.SpuUpTo;

import java.io.IOException;
import java.util.List;

/**
 * @author Deng HongWei
 * @version 1.0
 * @date 2023/12/15
 */
public interface ProductSaveService {
    /**
     * 保存商品信息
     */
    boolean productStatusUp(List<SpuUpTo> spuUpTo) throws IOException;
}
