package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.Message;
import com.lostfound.entity.User;
import com.lostfound.mapper.MessageMapper;
import com.lostfound.mapper.UserMapper;
import com.lostfound.service.MessageService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {
    
    @Resource
    private UserMapper userMapper;
    
    @Override
    public Page<Message> pageList(Integer pageNum, Integer pageSize, Long userId, Integer type, Integer isRead) {
        Page<Message> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, Message::getToUserId, userId);
        wrapper.eq(type != null, Message::getType, type);
        wrapper.eq(isRead != null, Message::getIsRead, isRead);
        wrapper.orderByDesc(Message::getCreateTime);
        Page<Message> result = page(page, wrapper);
        result.getRecords().forEach(this::fillExtraInfo);
        return result;
    }
    
    private void fillExtraInfo(Message message) {
        if (message.getFromUserId() != null) {
            User user = userMapper.selectById(message.getFromUserId());
            if (user != null) {
                message.setFromUserName(user.getNickname() != null ? user.getNickname() : user.getUsername());
                message.setFromUserAvatar(user.getAvatar());
            }
        }
    }
    
    @Override
    public Long countUnread(Long userId) {
        return lambdaQuery().eq(Message::getToUserId, userId).eq(Message::getIsRead, 0).count();
    }
    
    @Override
    public boolean markAsRead(Long id) {
        Message message = getById(id);
        if (message == null) {
            throw new RuntimeException("消息不存在");
        }
        message.setIsRead(1);
        return updateById(message);
    }
    
    @Override
    public boolean markAllAsRead(Long userId) {
        return lambdaUpdate().eq(Message::getToUserId, userId).eq(Message::getIsRead, 0).set(Message::getIsRead, 1).update();
    }
}
