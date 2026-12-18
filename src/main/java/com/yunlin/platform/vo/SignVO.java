package com.yunlin.platform.vo;

import lombok.Data;

import java.util.List;

/**
 * calendar 用 List<Boolean> 而不是位图字符串：前端直接按索引渲染格子，不需要懂位运算。
 */
@Data
public class SignVO {

    /** 今天是否已签 */
    private Boolean signedToday;

    /** 连续签到天数，含跨月补算 */
    private Integer continuousDays;

    /** 累计积分 */
    private Integer totalPoints;

    /** 本月签到日历，长度等于当月天数 */
    private List<Boolean> calendar;
}
