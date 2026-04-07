package io.renren.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 地址匹配字典表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-18
 */
@Data
@TableName("address_dict")
public class AddressDictEntity {
    private Long id;

    /** 行政区划编码 */
    private String code;

    /** 上级行政区划编码 */
    private String parentCode;

    /** 完整名称 */
    private String fullName;

    /** 关键词 */
    private String keyword;

    /** 层级：1市 2区县 3乡镇 */
    private Integer level;
}