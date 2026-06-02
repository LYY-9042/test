package com.huice.test.rocketmq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.apache.rocketmq.common.message.Message;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderMessageProducer {


    private final DefaultMQProducer producer;
    @Value("${rocketmq.producer-group}")
    private String producerGroup;

     //发送订单消息
    public void sendOrderMessage(Long orderId, Long userId, String status) {
        // 构建消息内容（JSON 字符串）
        String body = String.format(
                "{\"orderId\":%d,\"userId\":%d,\"status\":\"%s\"}",
                orderId, userId, status
        );
        // 创建消息对象
        Message message = new Message("order-topic", "order-tag", body.getBytes());

        try {
            // 同步发送消息
            SendResult sendResult = producer.send(message);
            log.info("订单消息发送成功: orderId={}, sendResult={}",
                    orderId, sendResult);
        } catch (Exception e) {
            // 发送失败，记录错误日志
            log.error("订单消息发送失败: orderId={}, error={}",
                    orderId, e.getMessage());
        }
    }
    }

