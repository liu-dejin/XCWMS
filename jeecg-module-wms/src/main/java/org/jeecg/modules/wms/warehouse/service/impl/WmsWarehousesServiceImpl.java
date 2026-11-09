package org.jeecg.modules.wms.warehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.config.WarehouseDictEnum;
import org.jeecg.modules.wms.warehouse.entity.WmsWarehouses;
import org.jeecg.modules.wms.warehouse.mapper.WmsWarehousesMapper;
import org.jeecg.modules.wms.warehouse.service.IWmsWarehousesService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 仓库表
 * @Author: jeecg-boot
 * @Date:   2026-09-27
 * @Version: V1.0
 */
@Service
public class WmsWarehousesServiceImpl extends ServiceImpl<WmsWarehousesMapper, WmsWarehouses> implements IWmsWarehousesService {

    @Override
    public void add(WmsWarehouses wmsWarehouses) {
        String warehouseCode = wmsWarehouses.getWarehouseCode();
        // 校验唯一性
        LambdaQueryWrapper<WmsWarehouses> eq = new LambdaQueryWrapper<WmsWarehouses>().eq(WmsWarehouses::getWarehouseCode, warehouseCode);
        long count = this.count(eq);
        if (count > 0) {
            throw new JeecgBootException(String.format("仓库代码%s已存在", warehouseCode));
        }
        // 仓库的状态默认是创建
        wmsWarehouses.setStatus(WarehouseDictEnum.STATUS_CREATED.getCode());
        this.save(wmsWarehouses);

    }

    /**
     * 修改仓库
     *
     * @param wmsWarehouses
     */
    @Override
    public void edit(WmsWarehouses wmsWarehouses) {
        String warehouseCode = wmsWarehouses.getWarehouseCode();
        // 校验唯一性
        // sel * from wms_warehouses where warehouse_code = ? and id != ?
        LambdaQueryWrapper<WmsWarehouses> eq = new LambdaQueryWrapper<WmsWarehouses>().eq(WmsWarehouses::getWarehouseCode, warehouseCode).ne
(WmsWarehouses::getId, wmsWarehouses.getId());
        long count = this.count(eq);
        if (count > 0) {
            throw new JeecgBootException(String.format("仓库代码%s已存在", warehouseCode));
        }
        // 仓库的状态默认是创建
        wmsWarehouses.setStatus(WarehouseDictEnum.STATUS_CREATED.getCode());
        this.updateById(wmsWarehouses);
    }

    /**
     * 启用仓库
     *
     * @param id
     */
    @Override
    public void enable(String id) {
        // id查仓库
        WmsWarehouses wmsWarehouses = this.getById(id);
        // 仓库不存在
        if (wmsWarehouses == null) {
            throw new JeecgBootException(String.format("仓库不存在"));
        }
        // 仓库状态为创建或禁用时方可启用
        String status = wmsWarehouses.getStatus();
        if(!(status.equals(WarehouseDictEnum.STATUS_CREATED.getCode())|| status.equals(WarehouseDictEnum.STATUS_INACTIVE.getCode()))){
            throw new JeecgBootException("仓库为禁用时才能启用");
        }
        // 状态修改为启用
        wmsWarehouses.setStatus(WarehouseDictEnum.STATUS_ACTIVE.getCode());
        this.updateById(wmsWarehouses);
    }

    /**
     * 禁用仓库
     *
     * @param id
     */
    @Override
    public void disable(String id) {
// id查仓库
        WmsWarehouses wmsWarehouses = this.getById(id);
        // 仓库不存在
        if (wmsWarehouses == null) {
            throw new JeecgBootException(String.format("仓库不存在"));
        }
        // 仓库状态为启用时方可禁用
        String status = wmsWarehouses.getStatus();
        if( !status.equals(WarehouseDictEnum.STATUS_ACTIVE.getCode())){
            throw new JeecgBootException("仓库为启用时才能禁用");
        }
        // 状态修改为禁用
        wmsWarehouses.setStatus(WarehouseDictEnum.STATUS_INACTIVE.getCode());
        this.updateById(wmsWarehouses);
    }


}
