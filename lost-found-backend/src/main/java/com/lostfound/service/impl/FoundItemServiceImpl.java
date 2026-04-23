package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.Category;
import com.lostfound.entity.FoundItem;
import com.lostfound.entity.User;
import com.lostfound.mapper.CategoryMapper;
import com.lostfound.mapper.FoundItemMapper;
import com.lostfound.mapper.UserMapper;
import com.lostfound.service.FoundItemService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FoundItemServiceImpl extends ServiceImpl<FoundItemMapper, FoundItem> implements FoundItemService {
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private CategoryMapper categoryMapper;
    
    @Override
    public Page<FoundItem> pageList(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status, Integer auditStatus, Long userId) {
        Page<FoundItem> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FoundItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(keyword), FoundItem::getTitle, keyword)
                .or()
                .like(StringUtils.hasText(keyword), FoundItem::getItemName, keyword)
                .or()
                .like(StringUtils.hasText(keyword), FoundItem::getDescription, keyword);
        wrapper.eq(categoryId != null, FoundItem::getCategoryId, categoryId);
        wrapper.eq(status != null, FoundItem::getStatus, status);
        wrapper.eq(auditStatus != null, FoundItem::getAuditStatus, auditStatus);
        wrapper.eq(userId != null, FoundItem::getUserId, userId);
        wrapper.orderByDesc(FoundItem::getIsTop);
        wrapper.orderByDesc(FoundItem::getCreateTime);
        Page<FoundItem> result = page(page, wrapper);
        result.getRecords().forEach(this::fillExtraInfo);
        return result;
    }
    
    @Override
    public void fillExtraInfo(FoundItem item) {
        if (item.getUserId() != null) {
            User user = userMapper.selectById(item.getUserId());
            if (user != null) {
                item.setUserName(user.getNickname() != null ? user.getNickname() : user.getUsername());
                item.setUserAvatar(user.getAvatar());
            }
        }
        if (item.getCategoryId() != null) {
            Category category = categoryMapper.selectById(item.getCategoryId());
            if (category != null) {
                item.setCategoryName(category.getName());
            }
        }
    }
    
    @Override
    public boolean audit(Long id, Integer auditStatus, String auditReason, Long auditBy) {
        FoundItem item = getById(id);
        if (item == null) {
            throw new RuntimeException("信息不存在");
        }
        item.setAuditStatus(auditStatus);
        item.setAuditReason(auditReason);
        item.setAuditBy(auditBy);
        item.setAuditTime(LocalDateTime.now());
        if (auditStatus == 1) {
            item.setStatus(1);
        }
        return updateById(item);
    }
    
    @Override
    public boolean markClaimed(Long id) {
        FoundItem item = getById(id);
        if (item == null) {
            throw new RuntimeException("信息不存在");
        }
        item.setStatus(2);
        return updateById(item);
    }
    
    @Override
    public List<Map<String, Object>> countByDate() {
        return baseMapper.countByDate();
    }
    
    @Override
    public List<Map<String, Object>> countByCategory() {
        return baseMapper.countByCategory();
    }
    
    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", count());
        stats.put("pending", lambdaQuery().eq(FoundItem::getAuditStatus, 0).count());
        stats.put("published", lambdaQuery().eq(FoundItem::getStatus, 1).count());
        stats.put("claimed", lambdaQuery().eq(FoundItem::getStatus, 2).count());
        stats.put("today", lambdaQuery().ge(FoundItem::getCreateTime, java.time.LocalDate.now()).count());
        return stats;
    }
    
    @Override
    public boolean updateTopStatus(Long id, Integer isTop) {
        FoundItem item = getById(id);
        if (item == null) {
            throw new RuntimeException("信息不存在");
        }
        item.setIsTop(isTop);
        return updateById(item);
    }
}
