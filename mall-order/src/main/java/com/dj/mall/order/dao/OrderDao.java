package com.dj.mall.order.dao;

import com.dj.mall.order.entity.OrderEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单
 * 
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:15:42
 */
@Mapper
public interface OrderDao extends BaseMapper<OrderEntity> {
	
}
