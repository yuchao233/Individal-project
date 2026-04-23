package com.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.FoundItem;

import java.util.List;
import java.util.Map;

public interface FoundItemService extends IService<FoundItem> {
    Page<FoundItem> pageList(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status, Integer auditStatus, Long userId);
    boolean audit(Long id, Integer auditStatus, String auditReason, Long auditBy);
    boolean markClaimed(Long id);
    List<Map<String, Object>> countByDate();
    List<Map<String, Object>> countByCategory();
    Map<String, Object> getStats();
    boolean updateTopStatus(Long id, Integer isTop);
    void fillExtraInfo(FoundItem item);
}
