package com.matai.formula.enums;

import com.matai.core.util.SpringUtil;
import com.matai.formula.error.ErrorMessageProvider;
import com.matai.formula.util.ErrorMessageUtil;
import lombok.Getter;

/**
 * @author wenhao
 * @date 2023/03/29
 */
@Getter
public enum ErrorMessage {

    // 未定义错误
    E_0(0),
    // 未登录
    E_401(401),
    // 未授权
    E_403(403),
    // 资源不存在
    E_404(404),

    // region System Error: 1000~9999
    //ClassCastException
    CLASS_CAST(1004),
    //ClassNotFoundException
    CLASS_NOT_FOUND(1005),
    //Exception
    EXCEPTION(1008),
    //IndexOutOfBoundsException
    INDEX_OUT_OF_BOUNDS(1014),
    //NoSuchFieldException
    NO_SUCH_FIELD(1018),
    //NoSuchMethodException
    NO_SUCH_METHOD(1019),
    //NullPointerException
    NULL_POINTER(1020),
    //NumberFormatException
    NUMBER_FORMAT(1021),
    //FileNotFoundException
    FILE_NOT_FOUND(2003),
    //IOException
    IO(2007),
    // SQLException
    SQL(3001),
    // endregion

    // region 通用异常: 10001~19999
    //xxx不能为空
    E_10001(10001),
    //xxx必须为空
    E_10002(10002),

    // 参数长度超过最大限制(String)
    E_10006(10006),
    // 参数长度低于最小限制(String)
    E_10007(10007),

    // 参数大于最大值(Integer)
    E_10008(10008),
    // 参数小于最小值(Integer)
    E_10009(10009),

    // 参数格式错误
    E_10010(10010),
    // 参数中含有非法字符
    E_10011(10011),

    // 邮箱格式非法
    E_10030(10030),
    // 日期格式非法
    E_10032(10032),
    // 日期时间格式非法
    E_10033(10033),
    // 枚举值非法
    E_10034(10034),
    // 手机号格式非法
    E_10035(10035),

    // 引用对象不存在
    E_10050(10050),
    // 引用对象重复
    E_10051(10051),
    // 对象已存在
    E_10060(10060),
    // 对象不存在
    E_10061(10061),

    // endregion
    ;

    private final int code;

    ErrorMessage(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public String getMessage() {
        try {
            ErrorMessageProvider provider = SpringUtil.getBean(ErrorMessageProvider.class);
            if (provider != null) {
                return provider.getMessage(this.code);
            }
        } catch (Exception e) {
            // 忽略异常，回退到原有逻辑
        }
        return ErrorMessageUtil.getMessage(this);
    }
}
