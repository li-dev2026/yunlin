package com.yunlin.platform.vo;


import lombok.Data;

/**
 * 给“我的”页面用，积分由积分流水汇总得到，不从实体直接取。
 */
@Data
public class UserVO {

    /** 用户ID */
    private String id;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 角色 */
    private Integer role;

    /** 当前积分 */
    private Integer points;
}
