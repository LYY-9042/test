package com.huice.test.service;

import com.huice.test.dto.OrderRequest;
import com.huice.test.entity.Order;

public interface OrderService {
    Order creat(OrderRequest request);
}
