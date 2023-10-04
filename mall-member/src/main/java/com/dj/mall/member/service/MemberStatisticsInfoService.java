package com.dj.mall.member.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.member.entity.MemberStatisticsInfoEntity;

import java.util.Map;

/**
 * 会员统计信息
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:13:31
 */
public interface MemberStatisticsInfoService extends IService<MemberStatisticsInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);
}

