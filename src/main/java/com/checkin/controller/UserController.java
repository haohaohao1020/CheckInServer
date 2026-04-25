package com.checkin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.checkin.common.Constants;
import com.checkin.common.Result;
import com.checkin.common.UserContext;
import com.checkin.entity.Department;
import com.checkin.entity.User;
import com.checkin.mapper.DepartmentMapper;
import com.checkin.mapper.UserMapper;
import com.checkin.vo.PageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@Api(tags = "用户管理接口")
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserMapper userMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @ApiOperation("获取用户列表")
    @GetMapping("/list")
    public Result<PageVO<User>> getUserList(
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        log.info("获取用户列表: userId={}, userName={}", UserContext.getUserId(), userName);

        if (!Constants.ROLE_ADMIN.equals(UserContext.getRole())) {
            return Result.forbidden();
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (userName != null && !userName.isEmpty()) {
            wrapper.like(User::getName, userName)
                    .or()
                    .like(User::getUsername, userName);
        }

        wrapper.orderByAsc(User::getId);

        Page<User> pageResult = userMapper.selectPage(new Page<>(page, pageSize), wrapper);

        PageVO<User> vo = new PageVO<>();
        vo.setList(pageResult.getRecords());
        vo.setTotal(pageResult.getTotal());
        vo.setPage(page);
        vo.setPageSize(pageSize);

        return Result.success(vo);
    }

    @ApiOperation("创建用户")
    @PostMapping("/create")
    public Result<Void> createUser(@RequestBody User user) {
        log.info("创建用户: userId={}, username={}", UserContext.getUserId(), user.getUsername());

        if (!Constants.ROLE_ADMIN.equals(UserContext.getRole())) {
            return Result.forbidden();
        }

        User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, user.getUsername())
                        .eq(User::getDeleted, 0)
                        .last("LIMIT 1")
        );

        if (existing != null) {
            return Result.error("用户名已存在");
        }

        user.setPassword(passwordEncoder.encode(Constants.DEFAULT_PASSWORD));
        user.setStatus(1);

        userMapper.insert(user);

        return Result.successMessage("创建成功");
    }

    @ApiOperation("管理员更新用户")
    @PostMapping("/admin-update")
    public Result<Void> updateUser(@RequestBody User user) {
        log.info("更新用户: userId={}, targetUserId={}", UserContext.getUserId(), user.getId());

        if (!Constants.ROLE_ADMIN.equals(UserContext.getRole())) {
            return Result.forbidden();
        }

        user.setPassword(null);
        user.setUsername(null);

        userMapper.updateById(user);

        return Result.successMessage("更新成功");
    }

    @ApiOperation("重置密码")
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@RequestParam Long userId) {
        log.info("重置密码: userId={}, targetUserId={}", UserContext.getUserId(), userId);

        if (!Constants.ROLE_ADMIN.equals(UserContext.getRole())) {
            return Result.forbidden();
        }

        User user = new User();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(Constants.DEFAULT_PASSWORD));

        userMapper.updateById(user);

        return Result.successMessage("密码已重置为: " + Constants.DEFAULT_PASSWORD);
    }
}
