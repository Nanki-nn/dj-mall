package com.dj.mall.search.service;

import com.dj.mall.search.vo.SearchParamVo;
import com.dj.mall.search.vo.SearchResultVo;

/**
 * 检索业务
 */
public interface SearchService {
    /**
     * 返回检索的结果
     */
    SearchResultVo search(SearchParamVo searchParamVo);
}

