package com.dj.mall.product.dao;

import com.dj.mall.product.entity.SpuInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * spu信息
 * 
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 14:01:53
 */
@Mapper
public interface SpuInfoDao extends BaseMapper<SpuInfoEntity> {

    /**
     * 远程调用成功：修改商品状态为上架
     */
    void updateSpuStatus(@Param("spuId") Long spuId, @Param("code") Integer code);
}
