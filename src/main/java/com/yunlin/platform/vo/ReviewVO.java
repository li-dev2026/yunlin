package com.yunlin.platform.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价列表不带 userId：前端不需要，带出去反而方便别人爬用户。
 */
@Data
public class ReviewVO {

    /** 评价ID */
    private String id;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 评分 */
    private Integer score;

    /** 内容 */
    private String content;

    /** AI 摘要，可能为空 */
    private String summary;

    /** 时间 */
    private LocalDateTime createTime;
}
