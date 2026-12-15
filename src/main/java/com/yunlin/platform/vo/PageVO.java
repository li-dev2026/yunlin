package com.yunlin.platform.vo;

import lombok.Data;

import java.util.List;

/**
 * 泛型封装，与 Result 组合成 Result<PageVO<ShopCardVO>>，前端拿到的结构永远一致。
 */
@Data
public class PageVO<T> {

    /** 总条数 */
    private Long total;

    /** 当前页 */
    private Long page;

    /** 每页条数 */
    private Long pageSize;

    /** 当前页数据 */
    private List<T> rows;
}
