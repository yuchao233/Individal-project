package com.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.annotation.RequireAdmin;
import com.lostfound.common.Result;
import com.lostfound.entity.User;
import com.lostfound.service.UserService;
import com.lostfound.util.JwtUtil;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    
    @Resource
    private UserService userService;
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        try {
            User loginUser = userService.login(user.getUsername(), user.getPassword());
            loginUser.setPassword(null);
            String token = JwtUtil.createToken(loginUser.getId(), loginUser.getUsername(), loginUser.getRole());
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", loginUser);
            return Result.success("登录成功", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            User newUser = userService.register(user);
            newUser.setPassword(null);
            return Result.success("注册成功", newUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/info")
    public Result<User> getInfo(HttpServletRequest request) {
        Long userId = JwtUtil.getUserId(request);
        User user = userService.getById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
    
    @PutMapping
    public Result<Boolean> update(@RequestBody User user, HttpServletRequest request) {
        try {
            Long userId = JwtUtil.getUserId(request);
            user.setId(userId);
            user.setPassword(null);
            user.setRole(null);
            user.setStatus(null);
            boolean success = userService.updateById(user);
            if (success) {
                return Result.success();
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/password")
    public Result<Boolean> changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            Long userId = JwtUtil.getUserId(request);
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");
            
            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            String encryptedOldPassword = DigestUtils.md5DigestAsHex(oldPassword.getBytes(StandardCharsets.UTF_8));
            if (!encryptedOldPassword.equals(user.getPassword())) {
                return Result.error("当前密码错误");
            }
            
            String encryptedNewPassword = DigestUtils.md5DigestAsHex(newPassword.getBytes(StandardCharsets.UTF_8));
            user.setPassword(encryptedNewPassword);
            boolean success = userService.updateById(user);
            if (success) {
                return Result.success();
            }
            return Result.error("修改失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @GetMapping("/page")
    public Result<Page<User>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Integer status,
                                    @RequestParam(required = false) Integer role) {
        Page<User> page = userService.pageList(pageNum, pageSize, keyword, status, role);
        page.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(page);
    }
    
    @RequireAdmin
    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            boolean success = userService.updateUserStatus(id, status);
            if (success) {
                return Result.success();
            }
            return Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @PutMapping("/resetPwd/{id}")
    public Result<Boolean> resetPassword(@PathVariable Long id) {
        try {
            boolean success = userService.resetPassword(id);
            if (success) {
                return Result.success();
            }
            return Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        return Result.success(userService.getUserStats());
    }
    
    @RequireAdmin
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean success = userService.removeById(id);
            if (success) {
                return Result.success();
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
