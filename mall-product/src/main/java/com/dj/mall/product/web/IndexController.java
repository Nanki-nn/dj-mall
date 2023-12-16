package com.dj.mall.product.web;

import com.dj.mall.product.entity.CategoryEntity;
import com.dj.mall.product.service.CategoryService;
import com.dj.mall.product.vo.Catelog2Vo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * @author Deng HongWei
 * @version 1.0
 * @date 2023/12/16
 */
@Controller
public class IndexController {

    @Autowired
    CategoryService categoryService;

    /**
     * 首页
     */
    @GetMapping({"/", "/index.html"})
    public String indexPage(Model model) {
        //T0001、查出所有的1级分类
        List<CategoryEntity> categoryEntities = categoryService.getLevel1Categorys();
        // 视图解析器进行拼串:
        //cLasspath:/templates/+返回值+.html
        model.addAttribute("categorys", categoryEntities);
        return "index";
    }

    //index/catalog.json
    @ResponseBody
    @GetMapping("/index/catalog.json")
    public Map<String, List<Catelog2Vo>> getCatalogJson(){
        return categoryService.getCatalogJson();
    }
}
