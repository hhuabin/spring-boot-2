package com.springboot2.common.contant;

import java.util.regex.Pattern;

/**
 * @author hhuabin
 * @description 正则表达式
 * @date 2026-11-26 11:38
 */
public class RegexConstants {

    /** 常量类，禁止实例化 */
    private RegexConstants() {}

    /** 身份证号码正则 */
    public static final String IDNO_STR = "^([1-6][1-9]|50)\\d{4}(19|20)\\d{2}((0[1-9])|1[0-2])(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$";

    /** 手机号正则 */
    public static final String PHONE_STR = "^(13[0-9]|14[01456879]|15[0-35-9]|16[2567]|17[0-8]|18[0-9]|19[0-35-9])\\d{8}$";

    /** 邮箱正则 */
    public static final String EMAIL_STR = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    /** 身份证号码正则（预编译） */
    public static final Pattern IDNO = Pattern.compile(IDNO_STR);

    /** 手机号正则（预编译） */
    public static final Pattern PHONE = Pattern.compile(PHONE_STR);

    /** 邮箱正则（预编译） */
    public static final Pattern EMAIL = Pattern.compile(EMAIL_STR);

}