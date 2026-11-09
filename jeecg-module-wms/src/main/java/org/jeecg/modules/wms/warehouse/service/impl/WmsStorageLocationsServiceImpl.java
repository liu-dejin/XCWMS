package org.jeecg.modules.wms.warehouse.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.config.WarehouseDictEnum;
import org.jeecg.modules.wms.warehouse.entity.WmsStorageLocations;
import org.jeecg.modules.wms.warehouse.mapper.WmsStorageLocationsMapper;
import org.jeecg.modules.wms.warehouse.service.IWmsStorageLocationsService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 储位表
 * @Author: jeecg-boot
 * @Date: 2026-09-27
 * @Version: V1.0
 */
@Service
public class WmsStorageLocationsServiceImpl extends ServiceImpl<WmsStorageLocationsMapper, WmsStorageLocations> implements IWmsStorageLocationsService {

    @Override
    public IPage<WmsStorageLocations> queryList(WmsStorageLocations wmsStorageLocations, Integer pageNo, Integer pageSize) {
        Page<WmsStorageLocations> p = PageHelper.startPage(pageNo, pageSize);
        List<WmsStorageLocations> locations = baseMapper.queryList(wmsStorageLocations);
        PageDTO<WmsStorageLocations> wmsStorageLocationsPageDTO = new PageDTO<>();
        wmsStorageLocationsPageDTO.setRecords(locations);
        wmsStorageLocationsPageDTO.setTotal(p.getTotal());
        wmsStorageLocationsPageDTO.setPages(p.getPages());
        wmsStorageLocationsPageDTO.setCurrent(pageNo);
        wmsStorageLocationsPageDTO.setSize(pageSize);
        return wmsStorageLocationsPageDTO;
    }

    /**
     * 启用储位
     *
     * @param id
     */
    @Override
    public void enable(String id) {
        if (getById(id) == null) {
            throw new JeecgBootException("储位不存在");
        }
        boolean update = lambdaUpdate().eq(WmsStorageLocations::getId, id)
                .in(WmsStorageLocations::getStatus, WarehouseDictEnum.STATUS_CREATED.getCode(), WarehouseDictEnum.STATUS_INACTIVE.getCode())
                .set(WmsStorageLocations::getStatus, WarehouseDictEnum.STATUS_ACTIVE.getCode())
                .update();

        if (!update) {
            if (getById(id) == null) {
                throw new JeecgBootException("储位不存在");
            }
            throw new JeecgBootException("储位已启用，请勿重复操作");
        }
    }

    /**
     * 禁用储位
     *
     * @param id
     */
    @Override
    public void disable(String id) {
        if (getById(id) == null) {
            throw new JeecgBootException("储位不存在");
        }
        boolean update = lambdaUpdate().eq(WmsStorageLocations::getId, id)
                .in(WmsStorageLocations::getStatus, WarehouseDictEnum.STATUS_ACTIVE.getCode())
                .set(WmsStorageLocations::getStatus, WarehouseDictEnum.STATUS_INACTIVE.getCode())
                .update();

        if (!update) {
            if (getById(id) == null) {
                throw new JeecgBootException("储位不存在");
            }
            throw new JeecgBootException("储位已禁用，请勿重复操作");
        }
    }
}
