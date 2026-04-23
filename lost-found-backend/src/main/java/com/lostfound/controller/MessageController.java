package com.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.common.Result;
import com.lostfound.entity.Message;
import com.lostfound.service.MessageService;
import com.lostfound.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/message")
public class MessageController {
    
    @Resource
    private MessageService messageService;
    
    @GetMapping("/page")
    public Result<Page<Message>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) Integer type,
                                       @RequestParam(required = false) Integer isRead,
                                       HttpServletRequest request) {
        Long userId = JwtUtil.getUserId(request);
        Page<Message> page = messageService.pageList(pageNum, pageSize, userId, type, isRead);
        return Result.success(page);
    }
    
    @GetMapping("/unread")
    public Result<Long> countUnread(HttpServletRequest request) {
        Long userId = JwtUtil.getUserId(request);
        return Result.success(messageService.countUnread(userId));
    }
    
    @PutMapping("/read/{id}")
    public Result<Boolean> markAsRead(@PathVariable Long id) {
        try {
            boolean success = messageService.markAsRead(id);
            return success ? Result.success() : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/readAll")
    public Result<Boolean> markAllAsRead(HttpServletRequest request) {
        try {
            Long userId = JwtUtil.getUserId(request);
            boolean success = messageService.markAllAsRead(userId);
            return success ? Result.success() : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping
    public Result<Boolean> send(@RequestBody Message message, HttpServletRequest request) {
        try {
            message.setFromUserId(JwtUtil.getUserId(request));
            message.setIsRead(0);
            boolean success = messageService.save(message);
            return success ? Result.success() : Result.error("发送失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean success = messageService.removeById(id);
            return success ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
