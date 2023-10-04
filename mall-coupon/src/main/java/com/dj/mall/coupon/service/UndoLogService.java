package com.dj.mall.coupon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.coupon.entity.UndoLogEntity;

import java.util.Map;

/**
 * 
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:03:16
 */
public interface UndoLogService extends IService<UndoLogEntity> {

    PageUtils queryPage(Map<String, Object> params);
}

