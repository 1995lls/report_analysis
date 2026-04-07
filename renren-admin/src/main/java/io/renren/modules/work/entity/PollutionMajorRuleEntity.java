package io.renren.modules.work.entity;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 污染大类识别规则（工业级）
 *
 * @author Mark sunlightcs@gmail.com
 * @since 1.0.0 2026-01-08
 */
@Data
@TableName("pollution_major_rule")
public class PollutionMajorRuleEntity {

    /**
     * 
     */
	private Long id;
    @TableField("major_category")
    private String majorCategory;

    @TableField("include_words")
    private String includeWords;

    @TableField("exclude_words")
    private String excludeWords;
    /**
     * 优先级（越小越优先）
     */
	private Integer priority;
    /**
     * 命中分值
     */
	private Integer score;
    /**
     * 
     */
	private Integer enabled;
    /** 运行时缓存 */
    @TableField(exist = false)
    private Set<String> includeSet;
    @TableField(exist = false)
    private Set<String> excludeSet;

    public void init() {
        this.includeSet = split(includeWords);
        this.excludeSet = split(excludeWords);
    }

    public boolean hit(String text) {
        return includeSet.stream().anyMatch(text::contains)
                && excludeSet.stream().noneMatch(text::contains);
    }

    private Set<String> split(String s) {
        if (StrUtil.isBlank(s)) return Collections.emptySet();
        return Arrays.stream(s.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
    }
    /**
     * 工业级命中评分
     *
     * 规则：
     * 1️⃣ 命中 exclude → 直接 0 分
     * 2️⃣ 命中 include 数量 × score
     * 3️⃣ priority 作为最终加权（越小越优先）
     */
    public int hitScore(String text) {
        if (StrUtil.isBlank(text) || includeSet == null) {
            return 0;
        }

        // ❌ 排除词命中，直接否决
        for (String ex : excludeSet) {
            if (text.contains(ex)) {
                return 0;
            }
        }

        int hitCount = 0;
        for (String kw : includeSet) {
            if (text.contains(kw)) {
                hitCount++;
            }
        }

        if (hitCount == 0) {
            return 0;
        }

        int baseScore = hitCount * (score != null ? score : 10);

        // ⚠️ priority：越小越优先 → 转成加分
        int priorityBonus = priority != null ? (1000 - priority) : 0;

        return baseScore + priorityBonus;
    }
    public boolean hitInclude(String text) {
        if (StrUtil.isBlank(includeWords)) {
            return false;
        }
        for (String kw : includeWords.split(",")) {
            if (text.contains(kw.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean hitExclude(String text) {
        if (StrUtil.isBlank(excludeWords)) {
            return false;
        }
        for (String kw : excludeWords.split(",")) {
            if (text.contains(kw.trim())) {
                return true;
            }
        }
        return false;
    }

}