package com.yunlin.platform.vo;

import lombok.Data;

// 不返回手机号和密码，保证客户隐私
@Data
public class LoginVO {

    /** 登录令牌，前端存 localStorage */
    private String token;

    /** 用户ID，转字符串避免前端精度丢失 */
    private String userId;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 1用户 2商家 3运营，前端据此显示不同入口 */
    private Integer role;
}
