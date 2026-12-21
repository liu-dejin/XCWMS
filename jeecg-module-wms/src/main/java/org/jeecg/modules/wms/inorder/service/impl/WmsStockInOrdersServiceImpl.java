package org.jeecg.modules.wms.inorder.service.impl;

import cn.hutool.core.io.unit.DataUnit;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.wms.config.WarehouseDictEnum;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrders;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrderItems;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrderItemsMapper;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrdersMapper;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrderItemsService;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrdersService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 入库单主表
 * @Author: jeecg-boot
 * @Date: 2026-11-17
 * @Version: V1.0
 */
@Service
public class WmsStockInOrdersServiceImpl extends ServiceImpl<WmsStockInOrdersMapper, WmsStockInOrders> implements IWmsStockInOrdersService {

    @Autowired
    private WmsStockInOrdersMapper wmsStockInOrdersMapper;
    @Autowired
    private WmsStockInOrderItemsMapper wmsStockInOrderItemsMapper;
    @Autowired
    private IWmsStockInOrderItemsService wmsStockInOrderItemsService;


    @Autowired
    private RedisUtil redisUtil;


    /**
     * 添加一对多
     *
     * @param wmsStockInOrders
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(WmsStockInOrders wmsStockInOrders) {
        // 自动生成入库单编号
        String orderNumber = generateOwnerCode();
        wmsStockInOrders.setStatus(WarehouseDictEnum.INBOUND_INITIAL.getCode());
        wmsStockInOrders.setOrderNumber(orderNumber);
        wmsStockInOrdersMapper.insert(wmsStockInOrders);
    }

    /**
     * 生成货主编码
     *
     * @return
     */
    public String generateOwnerCode() {
        // 当前时间
        String now = DateUtils.now().substring(0, 10).replaceAll("-", "");
        String key = "wms:asn_number" + now;
        long incr = 0;
        try {
            incr = redisUtil.incr(key, 1);
            if (incr > 1) {
                // 设置过期时间 24小时+10S
                redisUtil.expire(key, 24 * 60 * 60 + 10);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
//        入库单号
        return now + String.format("%04d", incr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMain(WmsStockInOrders wmsStockInOrders, List<WmsStockInOrderItems> wmsStockInOrderItemsList) {

        // wmsStockInOrderItemsList不能为空
        if (wmsStockInOrderItemsList == null || wmsStockInOrderItemsList.size() <= 0) {
            throw new JeecgBootException("入库单明细不能为空");
        }

        // 先查入库单
        WmsStockInOrders old = wmsStockInOrdersMapper.selectById(wmsStockInOrders.getId());
        if (old == null) {
            throw new JeecgBootException("入库单不存在");
        }

        // 入库单状态
        String status = old.getStatus();

        // 初始状态，审核失败状态可以修改
        if (!(WarehouseDictEnum.INBOUND_INITIAL.getCode().equals(status) || WarehouseDictEnum.INBOUND_REJECTED.getCode().equals(status))) {
            throw new JeecgBootException("入库单状态不允许修改");
        }

        wmsStockInOrdersMapper.updateById(wmsStockInOrders);

        //1.先删除子表数据
        wmsStockInOrderItemsMapper.deleteByMainId(wmsStockInOrders.getId());

        List<WmsStockInOrderItems> mergeList = new ArrayList<>();

        // 对提交的入库单合并
        // 分组 <产品id, 入库单明细>
        Map<String, List<WmsStockInOrderItems>> collect = wmsStockInOrderItemsList.stream().collect(Collectors.groupingBy(WmsStockInOrderItems::getProductId));
        for (Map.Entry<String, List<WmsStockInOrderItems>> entry : collect.entrySet()) {
            // 取key/value 的value 明细表
            List<WmsStockInOrderItems> list = entry.getValue();
            WmsStockInOrderItems wmsStockInOrderItems = list.get(0);
            if (list.size() > 1) {
                // 合并 求和·
                int totalExpectedQuantity = list.stream().mapToInt(WmsStockInOrderItems::getExpectedQuantity).sum();
                wmsStockInOrderItems.setExpectedQuantity(totalExpectedQuantity);
            }
            // 明细设置入库单id
            wmsStockInOrderItems.setOrderId(wmsStockInOrders.getId());
            mergeList.add(wmsStockInOrderItems);

            wmsStockInOrderItemsService.saveBatch(mergeList);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delMain(String id) {
        wmsStockInOrderItemsMapper.deleteByMainId(id);
        wmsStockInOrdersMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for (Serializable id : idList) {
            wmsStockInOrderItemsMapper.deleteByMainId(id.toString());
            wmsStockInOrdersMapper.deleteById(id);
        }
    }

}
