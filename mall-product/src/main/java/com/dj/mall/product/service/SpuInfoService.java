package com.dj.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.common.utils.R;
import com.dj.mall.product.entity.SpuInfoEntity;
import com.dj.mall.product.vo.SpuSaveVo;

import java.util.Map;

/**
 * spu信息
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 14:01:53
 */
public interface SpuInfoService extends IService<SpuInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);

    void saveSpuInfo(SpuSaveVo spuSaveVo);

    PageUtils queryPageByCondition(Map<String, Object> params);

    /**
     * 商品上架：将所属的sku信息保存到elasticsearch中
     */
    R up(Long spuId);
}

