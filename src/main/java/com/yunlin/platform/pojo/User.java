package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
   用户：对应数据库中的表user
 */
@Data
@TableName
public class User {

    // 用户ID（主键）
    @TableId(type = IdType.AUTO)
    private Long id;
    // 手机号，同时也是登录账号
    private String phone;
    // 昵称
    private String nickname;
    // 用户头像
    private String avatar;
    // 密码，如果通过验证码登录此项为空
    private String password;
    // 角色：1用户 2商家 3. 运营
    private Integer role;
    // 所属商家（仅商家账户可用）
    private Long merchantId;
    // 状态 1正常 0 禁用
    private Integer status;
    // 创建时间
    private LocalDateTime createTime;
    // 更新时间
    private LocalDateTime updateTime;

}
