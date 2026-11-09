package org.jeecg.modules.wms.warehouse.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.config.WarehouseDictEnum;
import org.jeecg.modules.wms.warehouse.entity.WmsStorageZones;
import org.jeecg.modules.wms.warehouse.mapper.WmsStorageZonesMapper;
import org.jeecg.modules.wms.warehouse.service.IWmsStorageZonesService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 储区表
 * @Author: jeecg-boot
 * @Date:   2026-09-27
 * @Version: V1.0
 */
@Service
public class WmsStorageZonesServiceImpl extends ServiceImpl<WmsStorageZonesMapper, WmsStorageZones> implements IWmsStorageZonesService {

    /**
     * 分页查询储区表
     *
     * @param wmsStorageZones
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Override
    public IPage<WmsStorageZones> queryList(WmsStorageZones wmsStorageZones, Integer pageNo, Integer pageSize) {
        // 向ThreadLocal注入分数参数
        Page<WmsStorageZones> wmsStorageZonesPage = PageHelper.startPage(pageNo, pageSize);
        // 当执行mapper时被PageIntercepor拦截器 原始sql注入limit ? ?
        List<WmsStorageZones> wmsStorageZones1 = getBaseMapper().queryList(wmsStorageZones);
        PageDTO<WmsStorageZones> wmsStorageZonesPageDTO = new PageDTO<>();
        wmsStorageZonesPageDTO.setRecords(wmsStorageZones1); // 当前页数据
        wmsStorageZonesPageDTO.setTotal(wmsStorageZonesPage.getTotal()); //总记录数
        wmsStorageZonesPageDTO.setPages(wmsStorageZonesPage.getPages()); //总页数
        wmsStorageZonesPageDTO.setCurrent(pageNo);// 当前页码
        wmsStorageZonesPageDTO.setSize(pageSize);// 每页记录数
        return wmsStorageZonesPageDTO;
    }

    /**
     * 启用储区
     *
     * @param id
     */
    @Override
    public void enable(String id) {
        // 储区不存在则直接报错
        if (this.getById(id) == null) {
            throw new JeecgBootException("储区不存在");
        }
        // 仅「创建」或「禁用」状态可启用，条件更新可避免并发下的重复操作
        boolean updated = this.lambdaUpdate()
                .eq(WmsStorageZones::getId, id)
                .in(WmsStorageZones::getStatus,
                        WarehouseDictEnum.STATUS_CREATED.getCode(),
                        WarehouseDictEnum.STATUS_INACTIVE.getCode())
                .set(WmsStorageZones::getStatus, WarehouseDictEnum.STATUS_ACTIVE.getCode())
                .update();
        if (!updated) {
            if (this.getById(id) == null) {
                throw new JeecgBootException("储区不存在");
            }
            throw new JeecgBootException("储区已启用，请勿重复操作");
        }
    }

    /**
     * 禁用
     *
     * @param id
     */
    @Override
    public void disable(String id) {
        // 储区不存在则直接报错
        if (this.getById(id) == null) {
            throw new JeecgBootException("储区不存在");
        }
        // 仅「启用」状态可禁用
        boolean updated = this.lambdaUpdate()
                .eq(WmsStorageZones::getId, id)
                .eq(WmsStorageZones::getStatus, WarehouseDictEnum.STATUS_ACTIVE.getCode())
                .set(WmsStorageZones::getStatus, WarehouseDictEnum.STATUS_INACTIVE.getCode())
                .update();
        if (!updated) {
            throw new JeecgBootException("储区未启用，无法禁用");
        }
    }
}
