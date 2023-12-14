package com.dj.mall.ware.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.dj.mall.ware.vo.SkuHasStockVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.dj.mall.ware.entity.WareSkuEntity;
import com.dj.mall.ware.service.WareSkuService;
import com.dj.mall.common.utils.PageUtils;
import com.dj.mall.common.utils.R;



/**
 * 商品库存
 *
 * @author jn
 * @email 1113049408@qq.com
 * @date 2023-10-04 21:18:34
 */
@RestController
@RequestMapping("ware/waresku")
public class WareSkuController {
    @Autowired
    private WareSkuService wareSkuService;

    /**
     * 商品上架远程调用：通过skuId列表获取sku对应的库存信息
     */
    @PostMapping("/getSkusWareInfoBySkuIds")
    public R getSkusWareInfoBySkuIds(@RequestBody List<Long> skuIds){
        List<SkuHasStockVo> wareSkuEntities=wareSkuService.getSkusWareInfoBySkuIds(skuIds);
        return R.ok().setData(wareSkuEntities);
    }

    /**
     * 列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params){
        PageUtils page = wareSkuService.queryPage(params);

        return R.ok().put("page", page);
    }


    /**
     * 信息
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
		WareSkuEntity wareSku = wareSkuService.getById(id);

        return R.ok().put("wareSku", wareSku);
    }

    /**
     * 保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody WareSkuEntity wareSku){
		wareSkuService.save(wareSku);

        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody WareSkuEntity wareSku){
		wareSkuService.updateById(wareSku);

        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
		wareSkuService.removeByIds(Arrays.asList(ids));

        return R.ok();
    }

}
