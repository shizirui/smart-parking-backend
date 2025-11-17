package com.shizirui.controller.user;


import com.shizirui.pojo.dto.UserLoginDTO;
import com.shizirui.pojo.dto.UserRegisterDTO;
import com.shizirui.pojo.entity.User;
import com.shizirui.pojo.vo.UserLoginVO;
import com.shizirui.pojo.vo.UserRegisterVO;
import com.shizirui.properties.JwtProperties;
import com.shizirui.result.Result;
import com.shizirui.service.UserService;
import com.shizirui.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtProperties jwtProperties;

    @PostMapping("/register")
    public Result<UserRegisterVO> register(@RequestBody UserRegisterDTO userRegisterDTO){
        UserRegisterVO userRegisterVO = userService.register(userRegisterDTO);

        return Result.success(userRegisterVO);
    }


    @PostMapping("/login")
    private Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO){
        User user = userService.login(userLoginDTO);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        String jwt = JwtUtil.createJWT(jwtProperties.getSecret(),
                jwtProperties.getExpiration(),
                claims);

        UserLoginVO userLoginVO = UserLoginVO.builder()
                .token(jwt)
                .userId(user.getId())
                .username(user.getUsername())
                .expiresIn(jwtProperties.getExpiration())
                .build();

        return Result.success(userLoginVO);
    }



}
