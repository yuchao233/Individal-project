package com.lostfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lostfound.entity.LostItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface LostItemMapper extends BaseMapper<LostItem> {
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m-%d') as `date`, COUNT(*) as `count` FROM lost_item WHERE deleted = 0 AND create_time >= DATE_SUB(NOW(), INTERVAL 30 DAY) GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d') ORDER BY `date`")
    List<Map<String, Object>> countByDate();
    
    @Select("SELECT c.name as name, COUNT(l.id) as value FROM lost_item l LEFT JOIN category c ON l.category_id = c.id WHERE l.deleted = 0 GROUP BY l.category_id, c.name")
    List<Map<String, Object>> countByCategory();
}
