package com.dj.mall.search.service.impl;

import com.alibaba.fastjson.JSON;
import com.dj.mall.common.to.es.SpuUpTo;
import com.dj.mall.search.config.MallElasticSearchConfig;
import com.dj.mall.search.constant.EsConstant;
import com.dj.mall.search.service.ProductSaveService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Deng HongWei
 * @version 1.0
 * @date 2023/12/15
 */
@Service("productSaveService")
@Slf4j
public class ProductSaveServiceImpl implements ProductSaveService {
    @Resource
    RestHighLevelClient restHighLevelClient;

    /**
     * 保存商品信息
     */
    @Override
    public boolean productStatusUp(List<SpuUpTo> spuUpTo) throws IOException {
        //1.构造批量请求
        BulkRequest bulkRequest = new BulkRequest();
        for (SpuUpTo upTo : spuUpTo) {
            //1.1、构造请求 指定es索引
            IndexRequest indexRequest = new IndexRequest(EsConstant.PRODUCT_INDEX);
            //1.2、设置id
            indexRequest.id(String.valueOf(upTo.getSkuId()));
            //1.3、设置数据
            String s = JSON.toJSONString(upTo);
            indexRequest.source(s, XContentType.JSON);
            //1.4、添加请求
            bulkRequest.add(indexRequest);
        }
        //2.执行批量请求
        BulkResponse bulk = restHighLevelClient.bulk(bulkRequest, MallElasticSearchConfig.COMMON_OPTIONS);
        boolean b = bulk.hasFailures();
        //获取上架的skuId
        List<String> collect = Arrays.stream(bulk.getItems()).map(item -> {
            return item.getId();
        }).collect(Collectors.toList());
        //3.如果批量错误
        //TODO 商品上架错误
        if (b){
            log.error("商品上架错误：{}",collect);
        }else {
            log.info("商品上架成功的打印：{}",collect);
        }
        return b;
    }
}

