package com.yunlin.platform.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yunlin.platform.dto.LoginFormDTO;
import com.yunlin.platform.pojo.User;
import com.yunlin.platform.vo.LoginVO;
import com.yunlin.platform.vo.UserVO;

/**
 * 用户与登录服务
 * <p>只定义能力，不写实现细节；返回 VO，不向调用方暴露实体以外的东西。</p>
 */
public interface UserService extends IService<User> {

    /** 发送验证码，60 秒内只允许一次 */
    void sendCode(String phone);

    /** 验证码登录，返回 token 与首屏信息 */
    LoginVO login(LoginFormDTO form);

    /** 退出登录，删除当前 token */
    void logout();

    /** 当前登录用户信息 */
    UserVO me();
}
