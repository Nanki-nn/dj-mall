package com.dj.mall.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.order.entity.OrderSettingEntity;

import java.util.Map;

/**
 * 订单配置信息
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:15:41
 */
public interface OrderSettingService extends IService<OrderSettingEntity> {

    PageUtils queryPage(Map<String, Object> params);
}

