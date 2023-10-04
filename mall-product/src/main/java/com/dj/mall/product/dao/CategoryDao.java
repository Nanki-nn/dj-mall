package com.dj.mall.product.dao;

import com.dj.mall.product.entity.CategoryEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品三级分类
 * 
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 14:01:54
 */
@Mapper
public interface CategoryDao extends BaseMapper<CategoryEntity> {
	
}
