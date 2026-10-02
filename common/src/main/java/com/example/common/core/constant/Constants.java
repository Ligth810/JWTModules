package com.example.common.core.constant;

/**
 * 通用常量信息
 *
 */
public interface Constants {
    /**
     * UTF-8 字符集
     */
    String UTF8 = "UTF-8";

    /**
     * GBK 字符集
     */
    String GBK = "GBK";

    /**
     * http请求
     */
    String HTTP = "http://";

    /**
     * https请求
     */
    String HTTPS = "https://";

    /**
     * 登录成功状态
     */
    String LOGIN_SUCCESS_STATUS = "0";

    /**
     * 登录失败状态
     */
    String LOGIN_FAIL_STATUS = "1";

    /**
     * 登录成功
     */
    String LOGIN_SUCCESS = "Success";

    /**
     * 注销
     */
    String LOGOUT = "Logout";

    /**
     * 注册
     */
    String REGISTER = "Register";

    /**
     * 登录失败
     */
    String LOGIN_FAIL = "Error";

    /**
     * 验证码 redis key
     */
    String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 短信验证码 redis key
     */
    String SMS_CAPTCHA_CODE_KEY = "sms_captcha_codes:";
    /**
     * 短信验证码重复发送 redis key
     */
    String SMS_CAPTCHA_TIME_KEY = "sms_captcha_times:";

    /**
     * 验证码有效期（分钟）
     */
    long CAPTCHA_EXPIRATION = 3;

    /**
     * 验证码发送间隔时间（分钟）
     */
    long CAPTCHA_SMSSENDINTERVAL = 1;

    /**
     * 多次登陆失败锁定时间（分钟）
     */
    long LOGINFAIL_LOCKTIME = 15;

    /**
     * 登陆失败key过期时间（小时）
     */
    long LOGINFAIL_EXPIRATION = 24;

    /**
     * 防重提交 redis key
     */
    String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 请求链路起始IP地址
     */
    String START_IP = "start_ip";

}