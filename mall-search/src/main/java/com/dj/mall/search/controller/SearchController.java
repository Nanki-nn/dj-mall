package com.dj.mall.search.controller;

import com.dj.mall.search.service.SearchService;
import com.dj.mall.search.vo.SearchParamVo;
import com.dj.mall.search.vo.SearchResultVo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 检索系统首页控制器
 */
@Controller
public class SearchController {

    @Resource
    SearchService searchService;

    @GetMapping(value = {"/","/list.html"})
    public String index(SearchParamVo searchParamVo, Model model, HttpServletRequest httpServletRequest){
        searchParamVo.set_queryString(httpServletRequest.getQueryString());//设置原始请求参数
        //在返回页面中设置检索结果
        SearchResultVo result = searchService.search(searchParamVo);
        model.addAttribute("result", result);
        return "list";
    }

}



