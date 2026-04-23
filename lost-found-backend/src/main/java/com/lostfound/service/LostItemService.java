package com.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.LostItem;

import java.util.List;
import java.util.Map;

public interface LostItemService extends IService<LostItem> {
    Page<LostItem> pageList(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status, Integer auditStatus, Long userId);
    boolean audit(Long id, Integer auditStatus, String auditReason, Long auditBy);
    boolean markFound(Long id);
    List<Map<String, Object>> countByDate();
    List<Map<String, Object>> countByCategory();
    Map<String, Object> getStats();
    boolean updateTopStatus(Long id, Integer isTop);
    void fillExtraInfo(LostItem item);
}
