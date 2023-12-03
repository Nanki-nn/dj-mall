package com.dj.mall.coupon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.to.SkuReductionTo;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.coupon.entity.SkuFullReductionEntity;

import java.util.Map;

/**
 * 商品满减信息
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:03:17
 */
public interface SkuFullReductionService extends IService<SkuFullReductionEntity> {

    PageUtils queryPage(Map<String, Object> params);

    void saveSkuReduction(SkuReductionTo skuReductionTo);
}

