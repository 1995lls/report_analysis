package io.renren.common.utils;

import cn.hutool.core.util.StrUtil;
import io.renren.common.exception.RenException;

import java.util.regex.Pattern;

/**
 * 密码强度校验工具
 */
public class PasswordValidatorUtils {

    // 至少8位，包含大写字母、小写字母、数字、特殊符号（可选）
    private static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$";

    public static void validate(String password) {
        if (StrUtil.isBlank(password)) {
            throw new RenException("密码不能为空");
        }
        if (!Pattern.matches(PASSWORD_PATTERN, password)) {
            throw new RenException("密码必须大于8位，并包含大小写字母、数字和特殊符号");
        }
    }
}