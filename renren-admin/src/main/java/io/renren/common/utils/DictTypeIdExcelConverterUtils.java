package io.renren.common.utils;


import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import io.renren.modules.sys.service.SysDictDataService;

public abstract class DictTypeIdExcelConverterUtils implements Converter<Integer> {
    protected abstract Long dictTypeId();

    @Override
    public Class<Integer> supportJavaTypeKey() {
        return Integer.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public WriteCellData<String> convertToExcelData(
            Integer value,
            ExcelContentProperty contentProperty,
            GlobalConfiguration globalConfiguration) {

        if (value == null) {
            return new WriteCellData<>("");
        }
        String label = DictCacheUtils.getLabel(dictTypeId(), value.toString());
        return new WriteCellData<>(label == null ? value.toString() : label);
    }

    @Override
    public Integer convertToJavaData(
            ReadCellData<?> cellData,
            ExcelContentProperty contentProperty,
            GlobalConfiguration globalConfiguration) {

        String value = DictCacheUtils.getValue(dictTypeId(), cellData.getStringValue());
        return value == null ? null : Integer.valueOf(value);
    }

}
