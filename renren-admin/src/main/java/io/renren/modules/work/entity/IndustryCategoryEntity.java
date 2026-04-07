package io.renren.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 行业分类对照表（大类-小类）
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Data
@TableName("industry_category")
public class IndustryCategoryEntity {

    /**
     * 主键
     */
	private Integer id;
    /**
     * 大类（如：制造业）
     */
	private String majorCategory;
    /**
     * 小类（如：农副食品加工业）
     */
	private String minorCategory;
}