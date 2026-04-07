package io.renren.common.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.renren.modules.sys.dao.SysDictDataDao;
import io.renren.modules.sys.entity.SysDictDataEntity;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DictCacheUtils {

    private static final Map<Long, Map<String, String>> VALUE_LABEL_CACHE = new ConcurrentHashMap<>();
    private static final Map<Long, Map<String, String>> LABEL_VALUE_CACHE = new ConcurrentHashMap<>();

    /**
     * 每次从 Spring 容器中获取，避免 static 注入问题
     */
    private static SysDictDataDao dictDataDao() {
        return SpringContextUtils.getBean(SysDictDataDao.class);
    }

    public static String getLabel(Long dictTypeId, String value) {
        if (value == null) return null;
        return VALUE_LABEL_CACHE
                .computeIfAbsent(dictTypeId, DictCacheUtils::loadValueLabelMap)
                .get(value);
    }

    public static String getValue(Long dictTypeId, String label) {
        if (label == null) return null;
        return LABEL_VALUE_CACHE
                .computeIfAbsent(dictTypeId, DictCacheUtils::loadLabelValueMap)
                .get(label);
    }

    private static Map<String, String> loadValueLabelMap(Long dictTypeId) {
        List<SysDictDataEntity> list = dictDataDao().selectList(
                new QueryWrapper<SysDictDataEntity>()
                        .eq("dict_type_id", dictTypeId)
        );
        return list.stream().collect(Collectors.toMap(
                SysDictDataEntity::getDictValue,
                SysDictDataEntity::getDictLabel,
                (a, b) -> a
        ));
    }

    private static Map<String, String> loadLabelValueMap(Long dictTypeId) {
        List<SysDictDataEntity> list = dictDataDao().selectList(
                new QueryWrapper<SysDictDataEntity>()
                        .eq("dict_type_id", dictTypeId)
        );
        return list.stream().collect(Collectors.toMap(
                SysDictDataEntity::getDictLabel,
                SysDictDataEntity::getDictValue,
                (a, b) -> a
        ));
    }

    public static void clear(Long dictTypeId) {
        VALUE_LABEL_CACHE.remove(dictTypeId);
        LABEL_VALUE_CACHE.remove(dictTypeId);
    }

    public static void clearAll() {
        VALUE_LABEL_CACHE.clear();
        LABEL_VALUE_CACHE.clear();
    }
}
