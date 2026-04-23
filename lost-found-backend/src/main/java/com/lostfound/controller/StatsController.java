package com.lostfound.controller;

import com.lostfound.common.Result;
import com.lostfound.service.FoundItemService;
import com.lostfound.service.LostItemService;
import com.lostfound.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stats")
public class StatsController {
    
    @Resource
    private UserService userService;
    
    @Resource
    private LostItemService lostItemService;
    
    @Resource
    private FoundItemService foundItemService;
    
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("userStats", userService.getUserStats());
        data.put("lostStats", lostItemService.getStats());
        data.put("foundStats", foundItemService.getStats());
        return Result.success(data);
    }
    
    @GetMapping("/trend")
    public Result<Map<String, Object>> trend() {
        Map<String, Object> data = new HashMap<>();
        data.put("lostTrend", lostItemService.countByDate());
        data.put("foundTrend", foundItemService.countByDate());
        return Result.success(data);
    }
    
    @GetMapping("/category")
    public Result<Map<String, Object>> category() {
        Map<String, Object> data = new HashMap<>();
        data.put("lostCategory", lostItemService.countByCategory());
        data.put("foundCategory", foundItemService.countByCategory());
        return Result.success(data);
    }
}
