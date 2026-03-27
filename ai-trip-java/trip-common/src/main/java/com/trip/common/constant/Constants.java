package com.trip.common.constant;

/**
 * 系统常量定义类
 * 存放项目中使用的静态常量
 */
public class Constants {

    /** 请求头中的Token键名 */
    public static final String TOKEN = "token";
    /** 用户信息缓存键名前缀 */
    public static final String USER_INFO = "userInfo";

    /** 成功状态码 */
    public static final int CODE_200 = 200;
    /** 客户端错误状态码 */
    public static final int CODE_400 = 400;
    /** 未授权状态码 */
    public static final int CODE_401 = 401;
    /** 禁止访问状态码 */
    public static final int CODE_403 = 403;
    /** 服务器错误状态码 */
    public static final int CODE_500 = 500;

    /** 普通用户角色 */
    public static final int USER_ROLE_NORMAL = 0;
    /** 商家角色 */
    public static final int USER_ROLE_MERCHANT = 1;
    /** 管理员角色 */
    public static final int USER_ROLE_ADMIN = 2;

    /** 订单状态：待支付 */
    public static final int ORDER_STATUS_WAIT_PAY = 0;
    /** 订单状态：已支付 */
    public static final int ORDER_STATUS_PAID = 1;
    /** 订单状态：已使用 */
    public static final int ORDER_STATUS_USED = 2;
    /** 订单状态：已取消 */
    public static final int ORDER_STATUS_CANCEL = 3;
    /** 订单状态：退款中 */
    public static final int ORDER_STATUS_REFUND = 4;

    /** 业务类型：酒店 */
    public static final int HOTEL_TYPE = 1;
    /** 业务类型：景点 */
    public static final int SCENIC_TYPE = 2;
}