package com.dj.mall.product.dao;

import com.dj.mall.product.entity.AttrEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品属性
 * 
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 14:01:54
 */
@Mapper
public interface AttrDao extends BaseMapper<AttrEntity> {

    List<Long> getSearchAttr(@Param("productAttrIds") List<Long> productAttrIds);
}
