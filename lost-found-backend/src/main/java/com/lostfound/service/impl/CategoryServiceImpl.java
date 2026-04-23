package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.Category;
import com.lostfound.mapper.CategoryMapper;
import com.lostfound.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    
    @Override
    public List<Category> listAll() {
        return lambdaQuery().eq(Category::getStatus, 1).orderByAsc(Category::getSort).list();
    }
    
    @Override
    public Page<Category> pageList(Integer pageNum, Integer pageSize, String keyword) {
        Page<Category> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(keyword), Category::getName, keyword);
        wrapper.orderByAsc(Category::getSort);
        return page(page, wrapper);
    }
    
    @Override
    public boolean updateStatus(Long id, Integer status) {
        Category category = getById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        category.setStatus(status);
        return updateById(category);
    }
}
