package com.dj.mall.search;

import com.dj.mall.search.constant.EsConstant;
import com.dj.mall.search.vo.SearchParamVo;
import org.apache.commons.lang.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 测试service
 */
@SpringBootTest
public class MyTest {



    private SearchRequest buildSearchRequest(SearchParamVo searchParamVo) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        /**
         * 查询
         */
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        //1.检索关键字
        if (!StringUtils.isEmpty(searchParamVo.getKeyword())) {
            boolQuery.must(QueryBuilders.matchQuery("skuTitle", searchParamVo.getKeyword()));
        }
        //2.过滤三级分类
        if (searchParamVo.getCatalog3Id() != null) {
            boolQuery.filter(QueryBuilders.termQuery("catalogId", searchParamVo.getCatalog3Id()));
        }
        //3.过滤是否有库存（这里不管有没有库存都放行）
//        if (searchParamVo.getHasStock() != null) {
//            boolQuery.filter(QueryBuilders.termQuery("hasStock", searchParamVo.getHasStock() == 1));
//        }
        //4.过滤价格区间：_500/1_500/500_
        if (!StringUtils.isEmpty(searchParamVo.getSkuPrice())) {
            String skuPrice = searchParamVo.getSkuPrice();
            String[] s = searchParamVo.getSkuPrice().split("_");
            if (s.length == 1) {
                if (skuPrice.startsWith("_")) {
                    boolQuery.filter(QueryBuilders.rangeQuery("skuPrice").lte(s[0]));
                }
                if (skuPrice.endsWith("_")) {
                    boolQuery.filter(QueryBuilders.rangeQuery("skuPrice").gte(s[0]));
                }
            } else {
                boolQuery.filter(QueryBuilders.rangeQuery("skuPrice").gte(s[0]).lte(s[1]));
            }
        }
        //5.过滤品牌
        if (searchParamVo.getBrandId() != null) {
            boolQuery.filter(QueryBuilders.termsQuery("brandId", searchParamVo.getBrandId()));
        }
        //6.过滤\属性
        if (searchParamVo.getAttrs() != null && searchParamVo.getAttrs().size() > 0) {
            //attr=1_5寸：8时&attrs=2_16G:8G
            for (String attr : searchParamVo.getAttrs()) {
                String[] attrInfo = attr.split("_");
                BoolQueryBuilder attrBoolQuery = QueryBuilders.boolQuery();
                //6.1、属性id
                attrBoolQuery.must(QueryBuilders.termQuery("attrs.attrId", attrInfo[0]));
                //6.2、属性值
                attrBoolQuery.must(QueryBuilders.termsQuery("attrs.attrValue", attrInfo[1].split(":")));
                boolQuery.filter(QueryBuilders.nestedQuery("attrs", attrBoolQuery, ScoreMode.None));
            }
        }
        searchSourceBuilder.query(boolQuery);
        /**
         * 排序
         * sort=saleCount_asc/desc
         * sort=skuPrice_asc/desc
         * sort=hotScore_asc/desc
         * 分页
         */
        //7.排序
        if (!StringUtils.isEmpty(searchParamVo.getSort())) {
            String[] sortInfo = searchParamVo.getSort().split("_");
            if (sortInfo[0].equalsIgnoreCase("skuPrice")) {
                if (sortInfo[1].equalsIgnoreCase(SortOrder.ASC.toString())) {
                    searchSourceBuilder.sort("skuPrice", SortOrder.ASC);
                }
                if (sortInfo[1].equalsIgnoreCase(SortOrder.DESC.toString())) {
                    searchSourceBuilder.sort("skuPrice", SortOrder.DESC);
                }
            }
        }
        //8.页码
        if (searchParamVo.getPageNum() != null) {
            searchSourceBuilder.from((searchParamVo.getPageNum() - 1) * EsConstant.SEARCH_PAGE_SIZE);
            searchSourceBuilder.size(EsConstant.SEARCH_PAGE_SIZE);
        }
        /**
         * 高亮、聚合
         */
        //9.高亮
        if (!StringUtils.isEmpty(searchParamVo.getKeyword())) {
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("skuTitle").preTags("<b style=color:red>").postTags("</b>");
            searchSourceBuilder.highlighter(highlightBuilder);
        }
//        //10.聚合
//        //10.1、品牌
//        TermsAggregationBuilder brandIdAgg = AggregationBuilders.terms("brand_agg").field("brandId").size(50);//品牌id
//        brandIdAgg.subAggregation(AggregationBuilders.terms("brand_name_agg").field("brandName").size(1));//品牌名
//        brandIdAgg.subAggregation(AggregationBuilders.terms("brand_img_agg").field("brandImg").size(1));//品牌图片
//        searchSourceBuilder.aggregation(brandIdAgg);
//        //10.2、分类
//        TermsAggregationBuilder catalogIdAgg = AggregationBuilders.terms("catalog_agg").field("catalogId").size(50);//分类id
//        catalogIdAgg.subAggregation(AggregationBuilders.terms("catalog_name_agg").field("catalogName").size(1));//分类名
//        searchSourceBuilder.aggregation(catalogIdAgg);
//        //10.3、属性
//        NestedAggregationBuilder attrsNestedAgg = AggregationBuilders.nested("attr_agg", "attrs");
//        TermsAggregationBuilder attrAgg = AggregationBuilders.terms("attr_id_agg").field("attrs.attrId").size(50);
//        attrAgg.subAggregation(AggregationBuilders.terms("attr_name_agg").field("attrs.attrName").size(1));
//        attrAgg.subAggregation(AggregationBuilders.terms("attr_value_agg").field("attrs.attrValue").size(50));
//        attrsNestedAgg.subAggregation(attrAgg);
//        searchSourceBuilder.aggregation(attrsNestedAgg);
        String s = searchSourceBuilder.toString();
        System.out.println("DSL=" + s);
        SearchRequest searchRequest = new SearchRequest(new String[]{EsConstant.PRODUCT_INDEX}, searchSourceBuilder);
        return searchRequest;
    }
}
