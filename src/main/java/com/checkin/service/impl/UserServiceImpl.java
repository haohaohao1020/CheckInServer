package com.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.checkin.common.Constants;
import com.checkin.common.UserContext;
import com.checkin.dto.LoginDTO;
import com.checkin.entity.Department;
import com.checkin.entity.Role;
import com.checkin.entity.User;
import com.checkin.exception.BusinessException;
import com.checkin.mapper.DepartmentMapper;
import com.checkin.mapper.RoleMapper;
import com.checkin.mapper.UserMapper;
import com.checkin.service.UserService;
import com.checkin.utils.JwtUtils;
import com.checkin.vo.LoginVO;
import com.checkin.vo.UserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    @Resource
    private JwtUtils jwtUtils;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        log.info("用户登录: username={}", loginDTO.getUsername());

        User user = getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        String roleCode = userMapper.selectRoleCodeByUserId(user.getId());
        if (roleCode == null) {
            roleCode = Constants.ROLE_USER;
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), roleCode);

        List<String> permissions = userMapper.selectPermissionsByUserId(user.getId());

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setPermissions(permissions);

        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        userInfoVO.setRole(roleCode);

        if (user.getDeptId() != null) {
            Department dept = departmentMapper.selectById(user.getDeptId());
            if (dept != null) {
                userInfoVO.setDepartment(dept.getDeptName());
            }
        }

        loginVO.setUserInfo(userInfoVO);

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());
        return loginVO;
    }

    @Override
    public void logout() {
        log.info("用户登出: userId={}", UserContext.getUserId());
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .eq(User::getDeleted, 0)
        );
    }
}
