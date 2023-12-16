package com.dj.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.product.entity.CategoryEntity;
import com.dj.mall.product.vo.Catelog2Vo;

import java.util.List;
import java.util.Map;

/**
 * 商品三级分类
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 14:01:54
 */
public interface CategoryService extends IService<CategoryEntity> {

    PageUtils queryPage(Map<String, Object> params);

    List<CategoryEntity> listWithTree();

    void removeMenusByIds(List<Long> asList);

    /*
     *找到catelogId的完整路径[父/子/孙]
     */
    Long[] findCatelogPath(Long catelogId);

    void updateCascade(CategoryEntity category);

    /**
     * 查出所有的1级分类
     */
    List<CategoryEntity> getLevellCategorys();

    /**
     * 查出所有分类
     */
    Map<String, List<Catelog2Vo>> getCatalogJson();

}

