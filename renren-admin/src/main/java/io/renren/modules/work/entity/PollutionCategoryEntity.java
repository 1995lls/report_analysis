package io.renren.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 污染分类对照表
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2025-12-19
 */
@Data
@TableName("pollution_category")
public class PollutionCategoryEntity {

    /**
     * 主键
     */
	private Integer id;
    /**
     * 污染大类
     */
	private String majorCategory;
    /**
     * 污染子类
     */
	private String minorCategory;
}