package com.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.Notice;

import java.util.List;

public interface NoticeService extends IService<Notice> {
    Page<Notice> pageList(Integer pageNum, Integer pageSize, String keyword);
    List<Notice> listTop();
    boolean updateTopStatus(Long id, Integer isTop);
}
