package io.renren.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 集中式生活饮用水水源地名单
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Data
@TableName("drinking_water_source")
public class DrinkingWaterSourceEntity {

    /**
     * 主键
     */
	private Integer id;
    /**
     * 序号
     */
	private Integer seqNo;
    /**
     * 城市名称（地市或自治州）
     */
	private String cityName;
    /**
     * 区县名称（仅县级有值）
     */
	private String countyName;
    /**
     * 水源地名称
     */
	private String sourceName;
    /**
     * 备注（如“国家考核”、“地下水”、“新增”等）
     */
	private String remark;
    /**
     * 层级：1=地市级，2=县级
     */
	private Integer level;
}