/**
 * Copyright (c) 2018 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package io.renren.modules.work.enums;

public enum AnalysisCategoryEnum {

    INDUSTRY(
            "industry_type",
            false,
            "industry"
    ),

    POLLUTION(
            "pollution_type",
            true,
            "pollutionType"
    );

    /** 数据库字段名 */
    private final String column;

    /** 是否需要拆分（逗号字段） */
    private final boolean needSplit;

    /** 参数名（MyBatis 用） */
    private final String paramName;

    AnalysisCategoryEnum(String column, boolean needSplit, String paramName) {
        this.column = column;
        this.needSplit = needSplit;
        this.paramName = paramName;
    }

    public String getColumn() {
        return column;
    }

    public boolean isNeedSplit() {
        return needSplit;
    }

    public String getParamName() {
        return paramName;
    }
}
