package com.ruoyi.bussiness.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 后台调整玩家资产冻结金额。 */
@Data
public class AssetFreezeVO {
    private Long userId;
    private String symbol;
    private Integer type;
    /** 正数增加冻结，负数减少冻结。 */
    private BigDecimal freezeDelta;
}
