package com.huice.test.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderRequest {
    //用户id
    private Long userId;
    //商品id
    private Long productId;
    //购买数量
    private Integer quantity;
    //单价
    private BigDecimal price;
}
