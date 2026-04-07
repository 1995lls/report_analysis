/**
 * Copyright (c) 2018 人人开源 All rights reserved.
 *
 * https://www.renren.io
 *
 * 版权所有，侵权必究！
 */

package io.renren.modules.work.enums;

public enum RegionLevelEnum {

    CITY("event_city", "cityName"),
    COUNTY("event_district", "districtName");

    private final String column;
    private final String alias;

    RegionLevelEnum(String column, String alias) {
        this.column = column;
        this.alias = alias;
    }

    public String getColumn() {
        return column;
    }

    public String getAlias() {
        return alias;
    }
}

