package com.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.annotation.RequireAdmin;
import com.lostfound.common.Result;
import com.lostfound.entity.LostItem;
import com.lostfound.service.LostItemService;
import com.lostfound.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/lost")
public class LostItemController {
    
    @Resource
    private LostItemService lostItemService;
    
    @PostMapping
    public Result<Boolean> add(@RequestBody LostItem item, HttpServletRequest request) {
        try {
            item.setUserId(JwtUtil.getUserId(request));
            item.setAuditStatus(0);
            item.setStatus(0);
            item.setViewCount(0);
            item.setLikeCount(0);
            item.setCollectCount(0);
            item.setIsTop(0);
            boolean success = lostItemService.save(item);
            if (success) {
                return Result.success();
            }
            return Result.error("发布失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping
    public Result<Boolean> update(@RequestBody LostItem item, HttpServletRequest request) {
        try {
            LostItem existItem = lostItemService.getById(item.getId());
            if (existItem == null) {
                return Result.error("信息不存在");
            }
            Long userId = JwtUtil.getUserId(request);
            Integer role = JwtUtil.getRole(request);
            if (role != 1 && !existItem.getUserId().equals(userId)) {
                return Result.error("无权限修改");
            }
            if (existItem.getAuditStatus() == 1) {
                return Result.error("已审核通过的信息不能修改");
            }
            item.setAuditStatus(0);
            boolean success = lostItemService.updateById(item);
            if (success) {
                return Result.success();
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/page")
    public Result<Page<LostItem>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Long categoryId,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(required = false) Integer auditStatus,
                                        @RequestParam(required = false) Long userId) {
        Page<LostItem> page = lostItemService.pageList(pageNum, pageSize, keyword, categoryId, status, auditStatus, userId);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    public Result<LostItem> getById(@PathVariable Long id) {
        LostItem item = lostItemService.getById(id);
        if (item != null) {
            item.setViewCount(item.getViewCount() + 1);
            lostItemService.updateById(item);
            lostItemService.fillExtraInfo(item);
        }
        return Result.success(item);
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id, HttpServletRequest request) {
        try {
            LostItem existItem = lostItemService.getById(id);
            if (existItem == null) {
                return Result.error("信息不存在");
            }
            Long userId = JwtUtil.getUserId(request);
            Integer role = JwtUtil.getRole(request);
            if (role != 1 && !existItem.getUserId().equals(userId)) {
                return Result.error("无权限删除");
            }
            boolean success = lostItemService.removeById(id);
            if (success) {
                return Result.success();
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @PutMapping("/audit/{id}")
    public Result<Boolean> audit(@PathVariable Long id, 
                                  @RequestParam Integer auditStatus,
                                  @RequestParam(required = false) String auditReason,
                                  HttpServletRequest request) {
        try {
            Long auditBy = JwtUtil.getUserId(request);
            boolean success = lostItemService.audit(id, auditStatus, auditReason, auditBy);
            if (success) {
                return Result.success();
            }
            return Result.error("审核失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/found/{id}")
    public Result<Boolean> markFound(@PathVariable Long id, HttpServletRequest request) {
        try {
            LostItem existItem = lostItemService.getById(id);
            if (existItem == null) {
                return Result.error("信息不存在");
            }
            Long userId = JwtUtil.getUserId(request);
            Integer role = JwtUtil.getRole(request);
            if (role != 1 && !existItem.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            boolean success = lostItemService.markFound(id);
            if (success) {
                return Result.success();
            }
            return Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @PutMapping("/top/{id}")
    public Result<Boolean> updateTop(@PathVariable Long id, @RequestParam Integer isTop) {
        try {
            boolean success = lostItemService.updateTopStatus(id, isTop);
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
        return Result.success(lostItemService.getStats());
    }
    
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getTrend() {
        return Result.success(lostItemService.countByDate());
    }
    
    @GetMapping("/category")
    public Result<List<Map<String, Object>>> getByCategory() {
        return Result.success(lostItemService.countByCategory());
    }
}
