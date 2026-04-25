package com.checkin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.checkin.dto.LoginDTO;
import com.checkin.entity.User;
import com.checkin.vo.LoginVO;

public interface UserService extends IService<User> {

    LoginVO login(LoginDTO loginDTO);

    void logout();

    User getByUsername(String username);
}
