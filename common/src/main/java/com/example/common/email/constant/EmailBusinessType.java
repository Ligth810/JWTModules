package com.example.common.email.constant;

/**
 * 邮件业务类型常量
 */
public class EmailBusinessType {

    private EmailBusinessType() {
    }

    /**
     * 用户注册
     */
    public static final String USER_REGISTER = "USER_REGISTER";

    /**
     * 用户登录
     */
    public static final String USER_LOGIN = "USER_LOGIN";

    /**
     * 重置密码
     */
    public static final String RESET_PASSWORD = "RESET_PASSWORD";

    /**
     * 修改邮箱
     */
    public static final String CHANGE_EMAIL = "CHANGE_EMAIL";

    /**
     * 绑定邮箱
     */
    public static final String BIND_EMAIL = "BIND_EMAIL";

    /**
     * 解绑邮箱
     */
    public static final String UNBIND_EMAIL = "UNBIND_EMAIL";

    /**
     * 支付验证
     */
    public static final String PAYMENT_VERIFY = "PAYMENT_VERIFY";

    /**
     * 身份验证
     */
    public static final String IDENTITY_VERIFY = "IDENTITY_VERIFY";

    /**
     * 安全操作验证
     */
    public static final String SECURITY_OPERATION = "SECURITY_OPERATION";

    /**
     * 测试
     */
    public static final String TEST = "TEST";

    /**
     * 默认（通用）
     */
    public static final String DEFAULT = "DEFAULT";
}