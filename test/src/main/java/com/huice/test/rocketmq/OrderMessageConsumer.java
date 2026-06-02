package com.huice.test.rocketmq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
//从 RocketMQ 订阅并消费订单消息
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderMessageConsumer {
    private final DefaultMQPushConsumer consumer;


    @Value("${rocketmq.consumer-group}")
    private String consumerGroup;

    public void subscribe() {
        try {
            // 订阅 order-topic 的 order-tag 消息
            consumer.subscribe("order-topic", "order-tag");
            // 启动消费者
            consumer.start();

            log.info("订阅并启动消费: topic=order-topic, group={}", consumerGroup);
        } catch (Exception e) {
            log.error("订阅失败: error={}", e.getMessage());
        }
    }

    //处理接收到的消息
    public void processMessage(MessageExt messageExt) {
        // 获取消息体内容
        String body = new String(messageExt.getBody());

        // 打印日志：记录收到的消息
        log.info("[MQ Consumer] 收到消息: topic={}, tags={}, body={}",
                messageExt.getTopic(),    // Topic
                messageExt.getTags(),     // Tag
                body                       // 消息内容（JSON）

        );
    }
}
