package com.huice.test.config;

import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.TransactionMQProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration  // 配置类，Spring 会扫描并加载
public class RocketMQConfig {

    /**
     * 从 application.yml 读取 NameServer 地址
     *
     * @Value 注解：注入配置文件中指定路径的值
     * 注意：需要在 @Configuration 类中使用，因为 Spring 此时还未完全初始化完成
     */
    @Value("${rocketmq.namesrv-addr}")
    private String namesrvAddr;


    //生产者组名称

    @Value("${rocketmq.producer-group}")
    private String producerGroup;


    //消费者组名称

    @Value("${rocketmq.consumer-group}")
    private String consumerGroup;


    //创建普通消息生产者

    @Bean
    public DefaultMQProducer defaultMQProducer() {
        DefaultMQProducer producer = new DefaultMQProducer(producerGroup);
        producer.setNamesrvAddr(namesrvAddr);  // 设置 NameServer 地址
        producer.setSendMsgTimeout(3000);      // 发送超时时间 3 秒
        return producer;
    }


    //创建事务消息生产者

    @Bean
    public TransactionMQProducer transactionMQProducer() {
        TransactionMQProducer producer = new TransactionMQProducer(producerGroup);
        producer.setNamesrvAddr(namesrvAddr);
        producer.setSendMsgTimeout(3000);
        return producer;
    }
    //创建消息消费者（Push 模式）

    @Bean
    public DefaultMQPushConsumer defaultMQPushConsumer() {
        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer(consumerGroup);
        consumer.setNamesrvAddr(namesrvAddr);
        consumer.setConsumeMessageBatchMaxSize(1);  // 每次拉取 1 条消息，逐条消费
        return consumer;
    }
}
