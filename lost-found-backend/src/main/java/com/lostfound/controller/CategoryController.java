package com.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.annotation.RequireAdmin;
import com.lostfound.common.Result;
import com.lostfound.entity.Category;
import com.lostfound.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {
    
    @Resource
    private CategoryService categoryService;
    
    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.success(categoryService.listAll());
    }
    
    @RequireAdmin
    @GetMapping("/page")
    public Result<Page<Category>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @RequestParam(required = false) String keyword) {
        return Result.success(categoryService.pageList(pageNum, pageSize, keyword));
    }
    
    @RequireAdmin
    @PostMapping
    public Result<Boolean> add(@RequestBody Category category) {
        try {
            category.setStatus(1);
            boolean success = categoryService.save(category);
            return success ? Result.success() : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @PutMapping
    public Result<Boolean> update(@RequestBody Category category) {
        try {
            boolean success = categoryService.updateById(category);
            return success ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean success = categoryService.removeById(id);
            return success ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            boolean success = categoryService.updateStatus(id, status);
            return success ? Result.success() : Result.error("操作失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
