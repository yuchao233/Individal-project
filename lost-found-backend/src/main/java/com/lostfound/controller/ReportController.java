package com.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.annotation.RequireAdmin;
import com.lostfound.common.Result;
import com.lostfound.entity.Report;
import com.lostfound.service.ReportService;
import com.lostfound.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/report")
public class ReportController {
    
    @Resource
    private ReportService reportService;
    
    @PostMapping
    public Result<Boolean> add(@RequestBody Report report, HttpServletRequest request) {
        try {
            report.setUserId(JwtUtil.getUserId(request));
            report.setStatus(0);
            boolean success = reportService.save(report);
            if (success) {
                return Result.success();
            }
            return Result.error("举报失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @GetMapping("/page")
    public Result<Page<Report>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) Integer status) {
        return Result.success(reportService.pageList(pageNum, pageSize, status));
    }
    
    @RequireAdmin
    @PutMapping("/handle/{id}")
    public Result<Boolean> handle(@PathVariable Long id,
                                   @RequestParam Integer status,
                                   @RequestParam(required = false) String handleResult,
                                   HttpServletRequest request) {
        try {
            Long handleBy = JwtUtil.getUserId(request);
            boolean success = reportService.handle(id, status, handleResult, handleBy);
            if (success) {
                return Result.success();
            }
            return Result.error("处理失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @RequireAdmin
    @DeleteMapping("/item/{id}")
    public Result<Boolean> deleteReportedItem(@PathVariable Long id) {
        try {
            boolean success = reportService.deleteReportedItem(id);
            if (success) {
                return Result.success();
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
