package com.dj.mall.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.order.entity.MqMessageEntity;

import java.util.Map;

/**
 * 
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:15:42
 */
public interface MqMessageService extends IService<MqMessageEntity> {

    PageUtils queryPage(Map<String, Object> params);
}

