package com.dj.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.product.entity.BrandEntity;

import java.util.Map;

/**
 * 品牌
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 14:01:54
 */
public interface BrandService extends IService<BrandEntity> {

    PageUtils queryPage(Map<String, Object> params);

    void updateByIdDetail(BrandEntity brand);
}

