package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.FoundItem;
import com.lostfound.entity.LostItem;
import com.lostfound.entity.Message;
import com.lostfound.entity.Report;
import com.lostfound.entity.User;
import com.lostfound.mapper.FoundItemMapper;
import com.lostfound.mapper.LostItemMapper;
import com.lostfound.mapper.MessageMapper;
import com.lostfound.mapper.ReportMapper;
import com.lostfound.mapper.UserMapper;
import com.lostfound.service.ReportService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private LostItemMapper lostItemMapper;
    
    @Resource
    private FoundItemMapper foundItemMapper;
    
    @Resource
    private MessageMapper messageMapper;
    
    @Override
    public Page<Report> pageList(Integer pageNum, Integer pageSize, Integer status) {
        Page<Report> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, Report::getStatus, status);
        wrapper.orderByDesc(Report::getCreateTime);
        Page<Report> result = page(page, wrapper);
        result.getRecords().forEach(this::fillExtraInfo);
        return result;
    }
    
    private void fillExtraInfo(Report report) {
        if (report.getUserId() != null) {
            User user = userMapper.selectById(report.getUserId());
            if (user != null) {
                report.setUserName(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        }
        if (report.getItemType() == 1 && report.getItemId() != null) {
            LostItem item = lostItemMapper.selectById(report.getItemId());
            if (item != null) {
                report.setItemTitle(item.getTitle());
            }
        } else if (report.getItemType() == 2 && report.getItemId() != null) {
            FoundItem item = foundItemMapper.selectById(report.getItemId());
            if (item != null) {
                report.setItemTitle(item.getTitle());
            }
        }
    }
    
    @Override
    public boolean handle(Long id, Integer status, String handleResult, Long handleBy) {
        Report report = getById(id);
        if (report == null) {
            throw new RuntimeException("举报记录不存在");
        }
        report.setStatus(status);
        report.setHandleResult(handleResult);
        report.setHandleBy(handleBy);
        report.setHandleTime(LocalDateTime.now());
        boolean success = updateById(report);
        
        if (success) {
            sendNotification(report, handleResult);
        }
        return success;
    }
    
    private void sendNotification(Report report, String handleResult) {
        Message message = new Message();
        message.setFromUserId(0L);
        message.setToUserId(report.getUserId());
        message.setTitle("举报处理结果通知");
        message.setContent("您举报的信息\"" + report.getItemTitle() + "\"已处理。处理结果：" + handleResult);
        message.setType(1);
        message.setIsRead(0);
        message.setRelatedId(report.getId());
        message.setRelatedType(3);
        message.setCreateTime(LocalDateTime.now());
        message.setDeleted(0);
        messageMapper.insert(message);
    }
    
    @Override
    public boolean deleteReportedItem(Long id) {
        Report report = getById(id);
        if (report == null) {
            throw new RuntimeException("举报记录不存在");
        }
        if (report.getStatus() != 1) {
            throw new RuntimeException("请先处理举报");
        }
        if (report.getItemType() == 1) {
            LambdaUpdateWrapper<LostItem> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(LostItem::getId, report.getItemId())
                        .set(LostItem::getDeleted, 1);
            lostItemMapper.update(null, updateWrapper);
        } else if (report.getItemType() == 2) {
            LambdaUpdateWrapper<FoundItem> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(FoundItem::getId, report.getItemId())
                        .set(FoundItem::getDeleted, 1);
            foundItemMapper.update(null, updateWrapper);
        }
        removeById(id);
        return true;
    }
}
