package com.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.Message;

public interface MessageService extends IService<Message> {
    Page<Message> pageList(Integer pageNum, Integer pageSize, Long userId, Integer type, Integer isRead);
    Long countUnread(Long userId);
    boolean markAsRead(Long id);
    boolean markAllAsRead(Long userId);
}
