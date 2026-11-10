package org.jeecg.modules.wms.goods.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.wms.goods.entity.WmsProducts;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 商品信息表
 * @Author: jeecg-boot
 * @Date:   2026-11-09
 * @Version: V1.0
 */
public interface IWmsProductsService extends IService<WmsProducts> {

    /**
     * 分页查询商品信息表
     * @param wmsProducts
     * @param pageNo
     * @param pageSize
     * @return
     */
    IPage<WmsProducts> queryList(WmsProducts wmsProducts, Integer pageNo, Integer pageSize);

    /**
     * 启用
     * @param id
     */
    void enable(String id);

    /**
     * 禁用
     * @param id
     */
    void disable(String id);
}
