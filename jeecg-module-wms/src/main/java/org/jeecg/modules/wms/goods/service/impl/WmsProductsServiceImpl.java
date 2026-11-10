package org.jeecg.modules.wms.goods.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.goods.entity.WmsProducts;
import org.jeecg.modules.wms.goods.mapper.WmsProductsMapper;
import org.jeecg.modules.wms.goods.service.IWmsProductsService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 商品信息表
 * @Author: jeecg-boot
 * @Date:   2026-11-09
 * @Version: V1.0
 */
@Service
public class WmsProductsServiceImpl extends ServiceImpl<WmsProductsMapper, WmsProducts> implements IWmsProductsService {

    /**
     * 分页查询商品信息表
     *
     * @param wmsProducts
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Override
    public IPage<WmsProducts> queryList(WmsProducts wmsProducts, Integer pageNo, Integer pageSize) {
        Page<Object> page = PageHelper.startPage(pageNo, pageSize);
        List<WmsProducts> records = baseMapper.queryList(wmsProducts);
        PageDTO<WmsProducts> pageDTO = new PageDTO<>();
        pageDTO.setRecords(records);
        pageDTO.setTotal(page.getTotal());
        pageDTO.setPages(page.getPages());
        pageDTO.setCurrent(pageNo);
        pageDTO.setSize(pageSize);
        return pageDTO;
    }

    private static final String STATUS_ENABLED = "1";
    private static final String STATUS_DISABLED = "0";

    /**
     * 启用商品信息
     *
     * @param id
     */
    @Override
    public void enable(String id) {
        if (getById(id) == null) {
            throw new JeecgBootException("商品信息不存在");
        }
        // 未启用（0）或未设置状态（null）时允许启用
        boolean update = lambdaUpdate()
                .eq(WmsProducts::getId, id)
                .and(w -> w.eq(WmsProducts::getStatus, STATUS_DISABLED).or().isNull(WmsProducts::getStatus))
                .set(WmsProducts::getStatus, STATUS_ENABLED)
                .update();
        if (!update) {
            if (getById(id) == null) {
                throw new JeecgBootException("商品信息不存在");
            }
            throw new JeecgBootException("商品信息已启用，请勿重复操作");
        }
    }

    /**
     * 禁用商品信息
     *
     * @param id
     */
    @Override
    public void disable(String id) {
        if (getById(id) == null) {
            throw new JeecgBootException("商品信息不存在");
        }
        boolean update = lambdaUpdate()
                .eq(WmsProducts::getId, id)
                .eq(WmsProducts::getStatus, STATUS_ENABLED)
                .set(WmsProducts::getStatus, STATUS_DISABLED)
                .update();
        if (!update) {
            if (getById(id) == null) {
                throw new JeecgBootException("商品信息不存在");
            }
            throw new JeecgBootException("商品信息未启用，无法禁用");
        }
    }
}
