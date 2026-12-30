package com.ruoyi.bussiness.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 客户查重资料。
 */
@Data
@TableName("t_customer_duplicate")
public class TCustomerDuplicate implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Excel(name = "手机号")
    private String phone;

    private String phoneNormalized;

    @Excel(name = "收款地址")
    private String address;

    private String addressNormalized;

    private String createBy;
    private Date createTime;
}
