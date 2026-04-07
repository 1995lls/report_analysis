package io.renren.modules.work.entity;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Arrays;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 污染小类识别规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-08
 */
@Data
@TableName("pollution_minor_rule")
public class PollutionMinorRuleEntity {

    /**
     * 
     */
	private Long id;
    @TableField("major_category")
    private String majorCategory;

    @TableField("minor_category")
    private String minorCategory;

    @TableField("keywords")
    private String keywords;

    /**
     * 命中分值
     */
	private Integer score;
    /**
     * 
     */
	private Integer enabled;
	private Integer priority;

    @TableField(exist = false)
    private Set<String> keywordSet;

    public void init() {
        this.keywordSet = Arrays.stream(keywords.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
    }

    public boolean hit(String text) {
        return keywordSet.stream().anyMatch(text::contains);
    }

    public int hitScore(String text) {
        if (StrUtil.isBlank(text)) {
            return 0;
        }

        int hitCount = 0;
        for (String kw : keywordSet) {
            if (text.contains(kw)) {
                hitCount++;
            }
        }

        if (hitCount == 0) {
            return 0;
        }

        int ruleScore = score != null ? score : 1;
        int rulePriority = priority != null ? priority : 1;

        return hitCount * ruleScore * rulePriority;
    }


}