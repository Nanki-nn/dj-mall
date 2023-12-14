package com.dj.mall.ware.dao;

import com.dj.mall.ware.entity.WareSkuEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品库存
 * 
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:18:34
 */
@Mapper
public interface WareSkuDao extends BaseMapper<WareSkuEntity> {
    /**
     * 添加入库信息
     */
    void addStock(@Param("skuId") Long skuId, @Param("wareId") Long wareId, @Param("skuNum") Integer skuNum);

    /**
     * 通过skuId获取剩余库存：库存量-锁定库存量
     */
    Long getStock(Long skuId);
}
