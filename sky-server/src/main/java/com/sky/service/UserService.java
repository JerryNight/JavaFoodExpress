package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;

/**
 * ClassName: UserService
 * Description:
 *
 * @Author lyt
 * @Create 2025/11/25 10:37
 * @Version 1.0
 */
public interface UserService {

    // 微信登录
    User wxLogin(UserLoginDTO userLoginDTO);
}
