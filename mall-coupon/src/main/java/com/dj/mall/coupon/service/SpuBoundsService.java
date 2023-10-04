package com.dj.mall.coupon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.coupon.entity.SpuBoundsEntity;

import java.util.Map;

/**
 * 商品spu积分设置
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:03:17
 */
public interface SpuBoundsService extends IService<SpuBoundsEntity> {

    PageUtils queryPage(Map<String, Object> params);
}

