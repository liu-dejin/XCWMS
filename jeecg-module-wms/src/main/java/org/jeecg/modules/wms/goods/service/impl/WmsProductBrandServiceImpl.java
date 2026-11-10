package org.jeecg.modules.wms.goods.service.impl;

import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.config.WarehouseDictEnum;
import org.jeecg.modules.wms.goods.entity.WmsProductBrand;
import org.jeecg.modules.wms.goods.mapper.WmsProductBrandMapper;
import org.jeecg.modules.wms.goods.service.IWmsProductBrandService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 商品品牌
 * @Author: jeecg-boot
 * @Date:   2026-11-09
 * @Version: V1.0
 */
@Service
public class WmsProductBrandServiceImpl extends ServiceImpl<WmsProductBrandMapper, WmsProductBrand> implements IWmsProductBrandService {

    /**
     * 启用商品品牌
     *
     * @param id
     */
    @Override
    public void enable(String id) {
        if (getById(id) == null) {
            throw new JeecgBootException("商品品牌不存在");
        }
        boolean update = lambdaUpdate()
                .eq(WmsProductBrand::getId, id)
                .in(WmsProductBrand::getStatus,
                        WarehouseDictEnum.STATUS_CREATED.getCode(),
                        WarehouseDictEnum.STATUS_INACTIVE.getCode())
                .set(WmsProductBrand::getStatus, WarehouseDictEnum.STATUS_ACTIVE.getCode())
                .update();
        if(!update){
            if(getById(id) == null){
                throw new JeecgBootException("商品品牌不存在");
            }
            throw new JeecgBootException("启用商品品牌失败");
        }
    }
    /**
     * 禁用商品品牌
     *
     * @param id
     */
    @Override
    public void disable(String id) {
        if(getById(id) == null){
            throw new JeecgBootException("商品品牌不存在");
        }
        boolean update = lambdaUpdate()
                .eq(WmsProductBrand::getId, id)
                .eq(WmsProductBrand::getStatus, WarehouseDictEnum.STATUS_ACTIVE.getCode())
                .set(WmsProductBrand::getStatus, WarehouseDictEnum.STATUS_INACTIVE.getCode())
                .update();
        if(!update){
            if(getById(id) == null){
                throw new JeecgBootException("商品品牌不存在");
            }
            throw new JeecgBootException("禁用商品品牌失败");
        }

    }
}
