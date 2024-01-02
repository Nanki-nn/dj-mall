package com.dj.mall.search.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.dj.mall.common.to.es.SpuUpTo;
import com.dj.mall.search.config.MallElasticSearchConfig;
import com.dj.mall.search.constant.EsConstant;
import com.dj.mall.search.service.SearchService;
import com.dj.mall.search.vo.SearchParamVo;
import com.dj.mall.search.vo.SearchResultVo;
import org.apache.commons.lang.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.nested.ParsedNested;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedLongTerms;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 检索业务
 */
@Service(value = "searchService")
public class SearchServiceImpl implements SearchService {

    @Resource
    RestHighLevelClient restHighLevelClient;

    /**
     * 返回检索的结果
     */
    @Override
    public SearchResultVo search(SearchParamVo searchParamVo) {
        //1.构建请求
        SearchRequest searchRequest = buildSearchRequest(searchParamVo);
        System.out.println("构建的请求" + searchRequest.source().toString());
        //2.执行请求
        SearchResponse response = null;
        try {
            response = restHighLevelClient.search(searchRequest, MallElasticSearchConfig.COMMON_OPTIONS);
        } catch (IOException e) {
            e.printStackTrace();
        }
        //3.封装返回结果
        SearchResultVo searchResultVo = buildSearchResultVo(response, searchParamVo);
        return searchResultVo;
    }
    //构建请求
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
        //10.聚合
        //10.1、品牌
        TermsAggregationBuilder brandIdAgg = AggregationBuilders.terms("brand_agg").field("brandId").size(50);//品牌id
        brandIdAgg.subAggregation(AggregationBuilders.terms("brand_name_agg").field("brandName").size(1));//品牌名
        brandIdAgg.subAggregation(AggregationBuilders.terms("brand_img_agg").field("brandImg").size(1));//品牌图片
        searchSourceBuilder.aggregation(brandIdAgg);
        //10.2、分类
        TermsAggregationBuilder catalogIdAgg = AggregationBuilders.terms("catalog_agg").field("catalogId").size(50);//分类id
        catalogIdAgg.subAggregation(AggregationBuilders.terms("catalog_name_agg").field("catalogName").size(1));//分类名
        searchSourceBuilder.aggregation(catalogIdAgg);
        //10.3、属性
        NestedAggregationBuilder attrsNestedAgg = AggregationBuilders.nested("attr_agg", "attrs");
        TermsAggregationBuilder attrAgg = AggregationBuilders.terms("attr_id_agg").field("attrs.attrId").size(50);
        attrAgg.subAggregation(AggregationBuilders.terms("attr_name_agg").field("attrs.attrName").size(1));
        attrAgg.subAggregation(AggregationBuilders.terms("attr_value_agg").field("attrs.attrValue").size(50));
        attrsNestedAgg.subAggregation(attrAgg);
        searchSourceBuilder.aggregation(attrsNestedAgg);

        SearchRequest searchRequest = new SearchRequest(new String[]{EsConstant.PRODUCT_INDEX}, searchSourceBuilder);
        return searchRequest;
    }

    //封装返回结果
    private SearchResultVo buildSearchResultVo(SearchResponse response, SearchParamVo searchParamVo) {
        SearchResultVo searchResultVo = new SearchResultVo();
        /**
         * 所有商品信息
         */
        //1.封装商品信息
        List<SpuUpTo> products = new ArrayList<>();
        SearchHit[] hits = response.getHits().getHits();
        for (SearchHit hit : hits) {
            String sourceAsString = hit.getSourceAsString();
            SpuUpTo sourceParseObject = JSON.parseObject(sourceAsString, new TypeReference<SpuUpTo>() {
            });
            HighlightField skuTitle = hit.getHighlightFields().get("skuTitle");
            if (skuTitle != null && !StringUtils.isEmpty(searchParamVo.getKeyword())) {
                sourceParseObject.setSkuTitle(skuTitle.getFragments()[0].string());
            }
            products.add(sourceParseObject);
        }
        searchResultVo.setProducts(products);
        /**
         * 涉及到的所有品牌
         */
        List<SearchResultVo.BrandVo> brands = new ArrayList<>();
        ParsedLongTerms brand_agg = response.getAggregations().get("brand_agg");
        for (Terms.Bucket bucket : brand_agg.getBuckets()) {
            SearchResultVo.BrandVo brandVo = new SearchResultVo.BrandVo();
            brandVo.setBrandId(bucket.getKeyAsNumber().longValue());//设置品牌id
            ParsedStringTerms brand_img_agg = bucket.getAggregations().get("brand_img_agg");
            brandVo.setBrandImg(brand_img_agg.getBuckets().get(0).getKeyAsString());//设置品牌图片
            ParsedStringTerms brand_name_agg = bucket.getAggregations().get("brand_name_agg");
            brandVo.setBrandName(brand_name_agg.getBuckets().get(0).getKeyAsString());//设置品牌名
            brands.add(brandVo);
        }
        searchResultVo.setBrands(brands);
        /**
         * 涉及到的所有分类
         */
        List<SearchResultVo.CatalogVo> catalogs = new ArrayList<>();
        ParsedLongTerms catalog_agg = response.getAggregations().get("catalog_agg");
        for (Terms.Bucket bucket : catalog_agg.getBuckets()) {
            SearchResultVo.CatalogVo catalogVo = new SearchResultVo.CatalogVo();
            catalogVo.setCatalogId(bucket.getKeyAsNumber().longValue());//设置分类id
            ParsedStringTerms catalog_name_agg = bucket.getAggregations().get("catalog_name_agg");
            catalogVo.setCatalogName(catalog_name_agg.getBuckets().get(0).getKeyAsString());//设置分类名
            catalogs.add(catalogVo);
        }
        searchResultVo.setCatalogs(catalogs);
        /**
         * 涉及到的所有属性
         */
        List<SearchResultVo.AttrVo> attrs = new ArrayList<>();
        ParsedNested attr_agg = response.getAggregations().get("attr_agg");
        ParsedLongTerms attr_id_agg = attr_agg.getAggregations().get("attr_id_agg");
        for (Terms.Bucket bucket : attr_id_agg.getBuckets()) {
            SearchResultVo.AttrVo attrVo = new SearchResultVo.AttrVo();
            attrVo.setAttrId((Long) bucket.getKey());//设置属性id
            ParsedStringTerms attr_name_agg = bucket.getAggregations().get("attr_name_agg");
            attrVo.setAttrName(attr_name_agg.getBuckets().get(0).getKeyAsString());//设置属性名
            ParsedStringTerms attr_value_agg = bucket.getAggregations().get("attr_value_agg");
            List<String> attrValues = attr_value_agg.getBuckets().stream().map(item -> item.getKeyAsString()
            ).collect(Collectors.toList());
            attrVo.setAttrValue(attrValues);//设置属性值
            attrs.add(attrVo);
        }
        searchResultVo.setAttrs(attrs);
        /**
         * 分页信息
         */
        long total = response.getHits().getTotalHits().value;//获取总记录数
        //设置总记录数
        searchResultVo.setTotal(total);
        //设置总页码
        Integer totalPage = (int) (total % EsConstant.SEARCH_PAGE_SIZE == 0 ? (total / EsConstant.SEARCH_PAGE_SIZE) : (total / EsConstant.SEARCH_PAGE_SIZE + 1));
        searchResultVo.setTotalPages(totalPage);
        //设置当前页码
        searchResultVo.setPageNum(searchParamVo.getPageNum());
        //设置页码列表
        List<Integer> pageNavs = new ArrayList<>();
        for (int i = 1; i <= totalPage; i++) {
            pageNavs.add(i);
        }
        searchResultVo.setPageNavs(pageNavs);

        /**
         * 面包屑
         */
        List<SearchResultVo.NavVo> navs=null;
        if(searchParamVo.getAttrs()!=null && searchParamVo.getAttrs().size()>0){
            navs=searchParamVo.getAttrs().stream().map(attr->{
                //attrs=1_2018:2019
                SearchResultVo.NavVo navVo = new SearchResultVo.NavVo();
                String[] str = attr.split("_");
                //1.属性名（在es返回中获取）
                for (Terms.Bucket bucket : attr_id_agg.getBuckets()) {
                    if(bucket.getKey().equals(Long.parseLong(str[0]))){
                        ParsedStringTerms attrNameAgg = bucket.getAggregations().get("attr_name_agg");
                        navVo.setNavName(attrNameAgg.getBuckets().get(0).getKeyAsString());
                    }
                }
                //2.属性值
                navVo.setNavValue(str[1]);
                //3.导航链接
                //3.1、获取请求参数
                String encode=null;
                try {
                    encode = URLEncoder.encode(attr, "UTF-8");
                    encode.replace("+","%20");//浏览器与java对空格的编码不一致
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                String queryString = searchParamVo.get_queryString();
                //3.2、将当前属性替换为空串
                String replace = queryString.replace("&attrs=" + encode, "");
                navVo.setLink("http://localhost:12000/list.html?"+replace);
                return navVo;
            }).collect(Collectors.toList());
        }
        searchResultVo.setNavs(navs);

        return searchResultVo;
    }

}


