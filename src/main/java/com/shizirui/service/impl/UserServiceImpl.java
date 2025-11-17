package com.shizirui.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shizirui.constant.MessageConstant;
import com.shizirui.constant.StatusConstant;
import com.shizirui.exception.AccountLockedException;
import com.shizirui.exception.AccountNotFoundException;
import com.shizirui.exception.PasswordErrorException;
import com.shizirui.mapper.UserMapper;
import com.shizirui.pojo.dto.UserLoginDTO;
import com.shizirui.pojo.dto.UserRegisterDTO;
import com.shizirui.pojo.entity.User;
import com.shizirui.pojo.vo.UserRegisterVO;
import com.shizirui.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;


    @Override
    public UserRegisterVO register(UserRegisterDTO userRegisterDTO) {
        User user = new User();
        BeanUtils.copyProperties(userRegisterDTO,user);
        //1.检查是否重名
        if (userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername())) != null) {
            throw new RuntimeException("用户名重复");
        }

        //2.手机号重复
        if (userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, user.getPhone())) != null) {
            throw new RuntimeException("手机号已存在");
        }

        //3.编译密码

        String password = user.getPassword();
        user.setPassword(passwordEncoder.encode(password));


        userMapper.insert(user);
        return new UserRegisterVO(user.getId(),user.getUsername());
    }

    @Override
    public User login(UserLoginDTO userLoginDTO) {

        String username = userLoginDTO.getUsername();
        User user = userMapper.findByUsername(username);

        String password = user.getPassword();

        //看用户是否存在
        if(user == null){
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //检查密码是否一致
        if(!passwordEncoder.matches(userLoginDTO.getPassword(),password)){
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (user.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        return user;
    }


}
