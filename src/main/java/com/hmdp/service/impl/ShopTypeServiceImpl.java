package com.hmdp.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.hmdp.utils.RedisConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result queryList() {
        // 1. 定义Redis中的缓存键
        String key = RedisConstants.CACHE_SHOPTYPE_KEY;

        // 2. 从Redis查询缓存
        String typeListJson = stringRedisTemplate.opsForValue().get(key);

        // 3. 如果缓存存在，直接返回转换后的列表
        if (StrUtil.isNotBlank(typeListJson)) {
            // 将JSON字符串转换为List<ShopType>
            List<ShopType> typeList =JSONUtil.toList(typeListJson, ShopType.class);
            return Result.ok(typeList);
        }

        // 4. 缓存不存在，查询数据库（按sort字段升序排序）
        List<ShopType> typeList = query().orderByAsc("sort").list();
        if (CollUtil.isEmpty(typeList)) {
            // 如果数据库查不到，返回错误
            return Result.fail("店铺类型不存在");
        }

        // 5. 将查询结果写入Redis缓存
        if (CollUtil.isNotEmpty(typeList)) {
            // 将列表转换为JSON字符串并存储
            stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(typeList));
        }

        // 6. 返回查询结果
        return Result.ok(typeList);
    }
}
