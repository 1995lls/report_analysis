package io.renren.modules.work.dao;

import io.renren.common.dao.BaseDao;

import io.renren.modules.work.entity.AddressDictEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 地址匹配字典表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-18
 */
@Mapper
public interface AddressDictDao extends BaseDao<AddressDictEntity> {
    List<AddressDictEntity> selectByLevel(@Param("level") Integer level);

    List<AddressDictEntity> selectByParentCode(@Param("parentCode") String parentCode);

    /**
     * 根据 code 查询地址字典
     */
    AddressDictEntity selectByCode(@Param("code") String code);

}