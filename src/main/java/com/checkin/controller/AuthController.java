package com.checkin.controller;

import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.dto.ChangePasswordDTO;
import com.checkin.dto.LoginDTO;
import com.checkin.entity.Department;
import com.checkin.entity.User;
import com.checkin.mapper.DepartmentMapper;
import com.checkin.mapper.UserMapper;
import com.checkin.service.UserService;
import com.checkin.vo.LoginVO;
import com.checkin.vo.UserInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Api(tags = "认证和用户接口")
@RestController
public class AuthController {

    @Resource
    private UserService userService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        log.info("用户登录请求: username={}", loginDTO.getUsername());
        LoginVO loginVO = userService.login(loginDTO);
        return Result.success("登录成功", loginVO);
    }

    @ApiOperation("获取用户信息")
    @GetMapping("/user/info")
    public Result<UserInfoVO> getUserInfo() {
        Long userId = UserContext.getUserId();
        log.info("获取用户信息: userId={}", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        UserInfoVO userInfo = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfo);

        String roleCode = userMapper.selectRoleCodeByUserId(userId);
        userInfo.setRole(roleCode);

        if (user.getDeptId() != null) {
            Department dept = departmentMapper.selectById(user.getDeptId());
            if (dept != null) {
                userInfo.setDepartment(dept.getDeptName());
            }
        }

        return Result.success(userInfo);
    }

    @ApiOperation("更新用户信息")
    @PostMapping("/user/info-update")
    public Result<Void> updateUserInfo(@RequestBody User user) {
        Long userId = UserContext.getUserId();
        log.info("更新用户信息: userId={}", userId);

        user.setId(userId);
        user.setUsername(null);
        user.setPassword(null);
        user.setRoleId(null);
        user.setStatus(null);

        userMapper.updateById(user);
        return Result.success();
    }

    @ApiOperation("修改密码")
    @PostMapping("/user/change-password")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordDTO dto) {
        Long userId = UserContext.getUserId();
        log.info("修改密码: userId={}", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            return Result.error("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);

        return Result.successMessage("密码修改成功");
    }
}
