package com.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {
    List<Category> listAll();
    Page<Category> pageList(Integer pageNum, Integer pageSize, String keyword);
    boolean updateStatus(Long id, Integer status);
}
