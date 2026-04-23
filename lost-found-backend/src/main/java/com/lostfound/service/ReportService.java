package com.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lostfound.entity.Report;

public interface ReportService extends IService<Report> {
    Page<Report> pageList(Integer pageNum, Integer pageSize, Integer status);
    boolean handle(Long id, Integer status, String handleResult, Long handleBy);
    boolean deleteReportedItem(Long id);
}
