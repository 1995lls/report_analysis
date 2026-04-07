package io.renren.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Arrays;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 行业小类识别规则
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-13
 */
@Data
@TableName("industry_minor_rule")
public class IndustryMinorRuleEntity {

    /** 主键 */
    private Integer id;

    /** 所属大类名称 */
    private String majorCategory;

    /** 行业小类名称 */
    private String minorCategory;

    /** 关键词（逗号分隔） */
    private String keywords;

    /** 命中分值（预留，可暂不使用） */
    private Integer score;

    /** 优先级（越大越优先） */
    private Integer priority;

    /** 是否启用 */
    private Integer enabled;

    // ================== 内存字段 ==================

    @TableField(exist = false)
    private Set<String> keywordSet;

    // ================== 初始化 ==================

    public void init() {
        if (keywords == null || keywords.isEmpty()) {
            this.keywordSet = Set.of();
            return;
        }
        this.keywordSet = Arrays.stream(keywords.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    // ================== 命中判断 ==================

    /**
     * 是否命中（不关心分数，只关心是否成立）
     */
    public boolean hit(String text) {
        if (text == null || text.isEmpty()) return false;
        return keywordSet.stream().anyMatch(text::contains);
    }
}