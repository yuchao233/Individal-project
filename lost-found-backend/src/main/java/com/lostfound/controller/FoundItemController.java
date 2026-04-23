package com.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.annotation.RequireAdmin;
import com.lostfound.common.Result;
import com.lostfound.entity.FoundItem;
import com.lostfound.service.FoundItemService;
import com.lostfound.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/found")
public class FoundItemController {
    
    @Resource
    private FoundItemService foundItemService;
    
    @PostMapping
    public Result<Boolean> add(@RequestBody FoundItem item, HttpServletRequest request) {
        try {
            item.setUserId(JwtUtil.getUserId(request));
            item.setAuditStatus(0);
            item.setStatus(0);
            item.setViewCount(0);
            item.setLikeCount(0);
            item.setCollectCount(0);
            item.setIsTop(0);
            boolean success = foundItemService.save(item);
            if (success) {
                return Result.success();
            }
            return Result.error("发布失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping
    public Result<Boolean> update(@RequestBody FoundItem item, HttpServletRequest request) {
        try {
            FoundItem existItem = foundItemService.getById(item.getId());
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
            boolean success = foundItemService.updateById(item);
            if (success) {
                return Result.success();
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/page")
    public Result<Page<FoundItem>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) Integer status,
                                         @RequestParam(required = false) Integer auditStatus,
                                         @RequestParam(required = false) Long userId) {
        Page<FoundItem> page = foundItemService.pageList(pageNum, pageSize, keyword, categoryId, status, auditStatus, userId);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    public Result<FoundItem> getById(@PathVariable Long id) {
        FoundItem item = foundItemService.getById(id);
        if (item != null) {
            item.setViewCount(item.getViewCount() + 1);
            foundItemService.updateById(item);
            foundItemService.fillExtraInfo(item);
        }
        return Result.success(item);
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id, HttpServletRequest request) {
        try {
            FoundItem existItem = foundItemService.getById(id);
            if (existItem == null) {
                return Result.error("信息不存在");
            }
            Long userId = JwtUtil.getUserId(request);
            Integer role = JwtUtil.getRole(request);
            if (role != 1 && !existItem.getUserId().equals(userId)) {
                return Result.error("无权限删除");
            }
            boolean success = foundItemService.removeById(id);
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
            boolean success = foundItemService.audit(id, auditStatus, auditReason, auditBy);
            if (success) {
                return Result.success();
            }
            return Result.error("审核失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/claim/{id}")
    public Result<Boolean> markClaimed(@PathVariable Long id, HttpServletRequest request) {
        try {
            FoundItem existItem = foundItemService.getById(id);
            if (existItem == null) {
                return Result.error("信息不存在");
            }
            Long userId = JwtUtil.getUserId(request);
            Integer role = JwtUtil.getRole(request);
            if (role != 1 && !existItem.getUserId().equals(userId)) {
                return Result.error("无权限操作");
            }
            boolean success = foundItemService.markClaimed(id);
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
            boolean success = foundItemService.updateTopStatus(id, isTop);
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
        return Result.success(foundItemService.getStats());
    }
    
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getTrend() {
        return Result.success(foundItemService.countByDate());
    }
    
    @GetMapping("/category")
    public Result<List<Map<String, Object>>> getByCategory() {
        return Result.success(foundItemService.countByCategory());
    }
}
