package com.huice.test.controller;

import com.huice.test.dto.OrderRequest;
import com.huice.test.dto.Result;
import com.huice.test.entity.Order;
import com.huice.test.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;



    @PostMapping
    public Result<Order> creat(OrderRequest request){
        Order order = orderService.creat(request);
        return Result.success(order);

    }
}
