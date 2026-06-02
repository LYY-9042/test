package com.huice.test.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class Order {
    private Long id;
     //用户ID（外键）
    private Long userId;
     //订单总金额
    private BigDecimal totalAmount;
    // 订单状态
     //0：创建（订单已创建，待支付）
     //1：已支付（用户已付款，等待发货）
     //2：已取消（用户取消或超时取消）
     //3：已完成（交易完成，评价等）
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
