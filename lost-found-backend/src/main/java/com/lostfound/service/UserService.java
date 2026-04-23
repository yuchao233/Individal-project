package com.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    User login(String username, String password);
    User register(User user);
    User getByUsername(String username);
    Page<User> pageList(Integer pageNum, Integer pageSize, String keyword, Integer status, Integer role);
    boolean updateUserStatus(Long id, Integer status);
    boolean resetPassword(Long id);
    Map<String, Object> getUserStats();
}
