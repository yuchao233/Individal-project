package com.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class FoundItem implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String itemName;
    private Long categoryId;
    private LocalDateTime foundTime;
    private String foundLocation;
    private String description;
    private String images;
    private String contactInfo;
    private Integer hideContact;
    private Integer status;
    private Integer auditStatus;
    private String auditReason;
    private Long auditBy;
    private LocalDateTime auditTime;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer isTop;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
    
    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String userAvatar;
}
