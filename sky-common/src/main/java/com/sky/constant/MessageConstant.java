package com.sky.constant;

/**
 * 业务提示信息常量。
 *
 * <p>作用：集中管理返回给前端的中文提示，避免提示语散落在 Controller / Service 中，
 * 后续统一修改文案时只需要改这一处。</p>
 *
 * <p>使用方式：Service 层校验失败时抛出 {@code BaseException(MessageConstant.XXX)}，
 * 由 GlobalExceptionHandler 统一包装成 {@code Result.error(msg)} 返回前端。</p>
 *
 * <p>注意：这里只存放“给用户看的提示语”；启用/禁用等业务状态值放在
 * StatusConstant，前端不要依赖具体文案做逻辑判断。</p>
 */
public class MessageConstant {

    public static final String PASSWORD_ERROR = "密码错误";
    public static final String OLD_PASSWORD_REQUIRED = "请输入原始密码";
    public static final String OLD_PASSWORD_ERROR = "原始密码错误";
    public static final String NEW_PASSWORD_INVALID = "新密码需为6-20位字母或数字";
    public static final String PASSWORD_NOT_MATCH = "两次输入的密码不一致";
    public static final String ACCOUNT_NOT_FOUND = "账号不存在";
    public static final String ACCOUNT_LOCKED = "账号被锁定";
    public static final String ALREADY_EXISTS = "已存在";
    public static final String UNKNOWN_ERROR = "未知错误";
    public static final String EMPLOYEE_NOT_FOUND = "员工不存在";
    public static final String USERNAME_EXISTS = "用户名已存在";
    public static final String CANNOT_DISABLE_SELF = "不能禁用当前登录账号";
    public static final String EMPLOYEE_ID_REQUIRED = "员工id不能为空";
    public static final String INVALID_USERNAME = "登录账号需为4-20位字母、数字或下划线";
    public static final String INVALID_NAME = "员工姓名需为2-20个字符";
    public static final String INVALID_PHONE = "手机号格式不正确";
    public static final String INVALID_SEX = "性别参数错误";
    public static final String INVALID_ID_NUMBER = "身份证号格式不正确";
    public static final String INVALID_STATUS = "状态参数错误";
    public static final String USER_NOT_LOGIN = "用户未登录";
    public static final String LOGIN_FAILED = "登录失败";
    public static final String UPLOAD_FAILED = "文件上传失败";
    public static final String UPLOAD_FILE_EMPTY = "上传文件不能为空";
    public static final String UPLOAD_FILE_TOO_LARGE = "图片大小不能超过2M";
    public static final String UPLOAD_FILE_TYPE_ERROR = "仅支持jpg、jpeg、png格式的图片";
    public static final String PASSWORD_EDIT_FAILED = "密码修改失败";
    public static final String DISH_ON_SALE = "起售中的菜品不能删除";
    public static final String DISH_NOT_FOUND = "菜品不存在";
    public static final String DISH_ID_REQUIRED = "菜品id不能为空";
    public static final String DISH_IDS_REQUIRED = "请选择要操作的菜品";
    public static final String INVALID_DISH_NAME = "菜品名称需为2-20个字符";
    public static final String INVALID_DISH_PRICE = "菜品价格需大于0且最多保留两位小数";
    public static final String INVALID_DISH_IMAGE = "菜品图片不能为空";
    public static final String INVALID_DISH_DESCRIPTION = "菜品描述不能超过200个字符";
    public static final String INVALID_DISH_CATEGORY = "菜品分类不存在或类型错误";
    public static final String INVALID_DISH_FLAVOR = "口味配置不完整";
    public static final String SETMEAL_ON_SALE = "起售中的套餐不能删除";
    public static final String SETMEAL_NOT_FOUND = "套餐不存在";
    public static final String SETMEAL_ID_REQUIRED = "套餐id不能为空";
    public static final String SETMEAL_IDS_REQUIRED = "请选择要操作的套餐";
    public static final String INVALID_SETMEAL_NAME = "套餐名称需为2-20个字符";
    public static final String INVALID_SETMEAL_PRICE = "套餐价格需大于0且最多保留两位小数";
    public static final String INVALID_SETMEAL_IMAGE = "套餐图片不能为空";
    public static final String INVALID_SETMEAL_DESCRIPTION = "套餐描述不能超过200个字符";
    public static final String INVALID_SETMEAL_CATEGORY = "套餐分类不存在或类型错误";
    public static final String INVALID_SETMEAL_DISH = "套餐菜品配置不完整";
    public static final String SETMEAL_DISH_NOT_FOUND = "套餐中的菜品不存在";
    public static final String INVALID_COPIES = "菜品份数必须大于0";
    public static final String DISH_BE_RELATED_BY_SETMEAL = "当前菜品关联了套餐,不能删除";
    public static final String CATEGORY_BE_RELATED_BY_SETMEAL = "当前分类关联了套餐,不能删除";
    public static final String CATEGORY_BE_RELATED_BY_DISH = "当前分类关联了菜品,不能删除";
    public static final String CATEGORY_NOT_FOUND = "分类不存在";
    public static final String CATEGORY_NAME_EXISTS = "分类名称已存在";
    public static final String CATEGORY_ID_REQUIRED = "分类id不能为空";
    public static final String INVALID_CATEGORY_TYPE = "分类类型错误";
    public static final String INVALID_CATEGORY_NAME = "分类名称不能为空且不超过32个字符";
    public static final String INVALID_SORT = "排序值不能小于0";
    public static final String SHOPPING_CART_IS_NULL = "购物车数据为空，不能下单";
    public static final String ADDRESS_BOOK_IS_NULL = "用户地址为空，不能下单";
    public static final String LOGIN_FAILED_BY_PASSWORD = "登录失败，密码错误";
    public static final String SETMEAL_ENABLE_FAILED = "套餐内包含未启售菜品，无法启售";
    public static final String ORDER_STATUS_ERROR = "订单状态错误";
    public static final String ORDER_NOT_FOUND = "订单不存在";
}
