package com.shizirui.service;


import com.shizirui.pojo.dto.UserLoginDTO;
import com.shizirui.pojo.dto.UserRegisterDTO;
import com.shizirui.pojo.entity.User;
import com.shizirui.pojo.vo.UserRegisterVO;

public interface UserService {


    UserRegisterVO register(UserRegisterDTO user);

    User login(UserLoginDTO userLoginDTO);
}
