package com.dj.mall.ware.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.ware.entity.WareSkuEntity;
import com.dj.mall.ware.vo.SkuHasStockVo;

import java.util.List;
import java.util.Map;

/**
 * 商品库存
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:18:34
 */
public interface WareSkuService extends IService<WareSkuEntity> {

    PageUtils queryPage(Map<String, Object> params);

    /**
     * 添加库存
     * @param skuId
     * @param wareId
     * @param skuNum
     */
    void addStock(Long skuId, Long wareId, Integer skuNum);

    /**
     * 商品上架远程调用：通过skuId列表获取sku对应的库存信息
     */
    List<SkuHasStockVo> getSkusWareInfoBySkuIds(List<Long> skuIds);
}

