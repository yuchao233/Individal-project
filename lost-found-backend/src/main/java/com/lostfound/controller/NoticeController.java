package com.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.annotation.RequireAdmin;
import com.lostfound.common.Result;
import com.lostfound.entity.Notice;
import com.lostfound.service.NoticeService;
import com.lostfound.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {
    
    @Resource
    private NoticeService noticeService;
    
    @GetMapping("/top")
    public Result<List<Notice>> listTop() {
        return Result.success(noticeService.listTop());
    }
    
    @GetMapping("/page")
    public Result<Page<Notice>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String keyword) {
        return Result.success(noticeService.pageList(pageNum, pageSize, keyword));
    }
    
    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        return Result.success(noticeService.getById(id));
    }
    
    @RequireAdmin
    @PostMapping
    public Result<Boolean> add(@RequestBody Notice notice, HttpServletRequest request) {
        try {
            notice.setPublishBy(JwtUtil.getUserId(request));
            notice.setStatus(1);
            boolean success = noticeService.save(notice);
            return success ? Result.success() : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @PutMapping
    public Result<Boolean> update(@RequestBody Notice notice) {
        try {
            boolean success = noticeService.updateById(notice);
            return success ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean success = noticeService.removeById(id);
            return success ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @PutMapping("/top/{id}")
    public Result<Boolean> updateTop(@PathVariable Long id, @RequestParam Integer isTop) {
        try {
            boolean success = noticeService.updateTopStatus(id, isTop);
            return success ? Result.success() : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
