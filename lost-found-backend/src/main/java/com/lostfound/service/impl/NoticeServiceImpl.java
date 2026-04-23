package com.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lostfound.entity.Notice;
import com.lostfound.entity.User;
import com.lostfound.mapper.NoticeMapper;
import com.lostfound.mapper.UserMapper;
import com.lostfound.service.NoticeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
    
    @Resource
    private UserMapper userMapper;
    
    @Override
    public Page<Notice> pageList(Integer pageNum, Integer pageSize, String keyword) {
        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(keyword), Notice::getTitle, keyword);
        wrapper.orderByDesc(Notice::getIsTop);
        wrapper.orderByDesc(Notice::getCreateTime);
        Page<Notice> result = page(page, wrapper);
        result.getRecords().forEach(this::fillExtraInfo);
        return result;
    }
    
    private void fillExtraInfo(Notice notice) {
        if (notice.getPublishBy() != null) {
            User user = userMapper.selectById(notice.getPublishBy());
            if (user != null) {
                notice.setPublisherName(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        }
    }
    
    @Override
    public List<Notice> listTop() {
        return lambdaQuery().eq(Notice::getStatus, 1).eq(Notice::getIsTop, 1).orderByDesc(Notice::getCreateTime).list();
    }
    
    @Override
    public boolean updateTopStatus(Long id, Integer isTop) {
        Notice notice = getById(id);
        if (notice == null) {
            throw new RuntimeException("公告不存在");
        }
        notice.setIsTop(isTop);
        return updateById(notice);
    }
}
