package com.huice.test.service.impl;

import com.huice.test.compent.RedisLockComponent;
import com.huice.test.dto.OrderRequest;
import com.huice.test.entity.Order;
import com.huice.test.entity.Product;
import com.huice.test.mapper.OrderMapper;
import com.huice.test.mapper.ProductMapper;
import com.huice.test.rocketmq.OrderMessageProducer;
import com.huice.test.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceimpl implements OrderService {
    private final ProductMapper productMapper;
    private final RedisLockComponent redisLockComponent;
    private final OrderMapper orderMapper;
    private final OrderMessageProducer orderMessageProducer;

    @Override
    @Transactional(rollbackOn = Exception.class)//异常回滚
    public Order creat(OrderRequest request) {
        Product product = productMapper.findById(request.getProductId());
        if (product == null) {
            throw new RuntimeException("Product not found");
        }
        //获取分布式锁
        //key
        String lockKey = "product:stock:" + request.getProductId();
        //锁，3000ms过期
        boolean locked = redisLockComponent.tryLock(lockKey, 3000);
         //锁失败
        if (!locked) {
            throw new RuntimeException("获取锁失败");
        }

        try {
            // 再次检查库存
            product = productMapper.findById(request.getProductId());
            if (product.getStock() < request.getQuantity()) {
                throw new RuntimeException("库存不足，当前库存：" + product.getStock());
            }

            // SQL: UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?
            // 返回值：1=成功，0=失败（库存不足）
            int rows = productMapper.decreaseStock(request.getProductId(), request.getQuantity());
            if (rows == 0) {
                throw new RuntimeException("库存扣减失败");
            }


            Order order = new Order();
            order.setUserId(request.getUserId());
            // 计算订单总金额 = 单价 × 数量
            order.setTotalAmount(request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            order.setStatus(0);  // 初始状态：创建
            orderMapper.insert(order);
            log.info("[Order] Order created: orderId={}, userId={}", order.getId(), request.getUserId());


            // 第7步：发送 MQ 消息通知下游系统
            // 消息内容：订单ID、用户ID、状态
            // 消费者：库存服务（更新库存统计）、通知服务（发送短信/邮件）
            orderMessageProducer.sendOrderMessage(order.getId(), request.getUserId(), "CREATED");

            return order;

        } finally {
         //释放分布式锁
            redisLockComponent.unlock(lockKey);
            log.debug("[Order] Lock released: key={}", lockKey);
        }

    }
}
