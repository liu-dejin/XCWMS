package org.jeecg.modules.wms.goods.service;

import org.jeecg.modules.wms.goods.entity.WmsProductBrand;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 商品品牌
 * @Author: jeecg-boot
 * @Date:   2026-11-09
 * @Version: V1.0
 */
public interface IWmsProductBrandService extends IService<WmsProductBrand> {

    /**
     * 启用商品品牌
     * @param id
     */
    void enable(String id);

    /**
     * 禁用商品品牌
     * @param id
     */
    void disable(String id);
}
