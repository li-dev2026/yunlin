package com.yunlin.platform.vo;

import lombok.Data;

/**
 * rank 由服务端算，别让前端用数组下标，分页之后下标会错。
 */
@Data
public class HotShopVO {

    /** 名次，从 1 开始 */
    private Integer rank;

    /** 门店ID */
    private String shopId;

    /** 门店名称 */
    private String name;

    /** 封面图 */
    private String cover;

    /** 热度分 */
    private Double score;
}
