package com.dj.mall.search.vo;

import com.dj.mall.common.to.es.SpuUpTo;
import lombok.Data;

import java.util.List;

/**
 * 检索结果返回
 */
@Data
public class SearchResultVo {
    /**
     * 查询到所有商品的商品信息
     */
    private List<SpuUpTo> products;

    /**
     * 以下是分页信息
     */
    private Integer pageNum;//当前页码
    private Long total;//总共记录数
    private Integer totalPages;//总页码

    /**
     * 当前查询到的结果，所有设计的品牌
     */
    private List<BrandVo> brands;

    /**
     * 当前查询结果，所有涉及到的分类
     */
    private List<CatalogVo> catalogs;

    /**
     * 当前查询到的结果，所有涉及到的所有属性
     */
    private List<AttrVo> attrs;

    /**
     * 页码
     */
    private List<Integer> pageNavs;

    /**
     * 面包屑
     */
    private List<NavVo> Navs;

    //==================以上是要返回给页面的所有信息

    /**
     * 面包屑Vo
     */
    @Data
    public static class NavVo{
        private String navName;
        private String navValue;
        private String link;
    }
    /**
     * 品牌信息
     */
    @Data
    public static class BrandVo {

        private Long brandId; //品牌id
        private String brandName; //品牌名字
        private String brandImg; //品牌图片
    }
    /**
     * 分类信息
     */
    @Data
    public static class CatalogVo {

        private Long catalogId; //分类id
        private String CatalogName; //品牌名字
    }
    /**
     * 属性信息
     */
    @Data
    public static class AttrVo {
        
        private Long attrId; //属性id
        private String attrName; //属性名字
        private List<String> attrValue; //属性值
    }
}
