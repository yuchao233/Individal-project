package com.lostfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lostfound.entity.FoundItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface FoundItemMapper extends BaseMapper<FoundItem> {
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m-%d') as `date`, COUNT(*) as `count` FROM found_item WHERE deleted = 0 AND create_time >= DATE_SUB(NOW(), INTERVAL 30 DAY) GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d') ORDER BY `date`")
    List<Map<String, Object>> countByDate();
    
    @Select("SELECT c.name as name, COUNT(f.id) as value FROM found_item f LEFT JOIN category c ON f.category_id = c.id WHERE f.deleted = 0 GROUP BY f.category_id, c.name")
    List<Map<String, Object>> countByCategory();
}
