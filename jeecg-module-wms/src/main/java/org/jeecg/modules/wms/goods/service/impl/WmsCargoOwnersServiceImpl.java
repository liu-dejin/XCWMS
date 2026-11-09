package org.jeecg.modules.wms.goods.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.wms.goods.entity.WmsCargoOwners;
import org.jeecg.modules.wms.goods.mapper.WmsCargoOwnersMapper;
import org.jeecg.modules.wms.goods.service.IWmsCargoOwnersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 货主表
 * @Author: jeecg-boot
 * @Date: 2026-06-27
 * @Version: V1.0
 */
@Service
public class WmsCargoOwnersServiceImpl extends ServiceImpl<WmsCargoOwnersMapper, WmsCargoOwners> implements IWmsCargoOwnersService {

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 货主添加
     *
     * @param wmsCargoOwners
     */
    @Override
    public void add(WmsCargoOwners wmsCargoOwners) {
        // C+五位序号   redis incr
        String code = generateOwnerCode();
        wmsCargoOwners.setOwnerCode(code);
        this.save(wmsCargoOwners);
    }

    /**
     * 生产货主表码
     *
     */
    public String generateOwnerCode() {
        long code;
        try {
            code = redisUtil.incr("WMS_CARGO_OWNERS_CODE", 1);
            return String.format("C%05d", code);
        } catch (Exception e) {
            throw new JeecgBootException("生成货主表码失败");
        }
    }
}
