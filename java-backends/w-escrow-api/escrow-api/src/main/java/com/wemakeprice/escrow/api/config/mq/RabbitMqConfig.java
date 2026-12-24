package com.wemakeprice.escrow.api.config.mq;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;

@RequiredArgsConstructor
@Conditional(MqCondition.class)
@EnableRabbit
public class RabbitMqConfig {

    private final WmpRabbitMqProperties wmpRabbitMqProperties;

    /**
     * RabbitTemplate
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(this.jsonMessageConverter());
        return rabbitTemplate;
    }

    /**
     * Queue 정보설정
     * Construct a new queue, given a name, durability, exclusive and auto-delete flags.
     * name : the name of the queue.
     * durable : true if we are declaring a durable queue (the queue will survive a server restart)
     * exclusive : true if we are declaring an exclusive queue (the queue will only be used by the declarer's connection)
     * autoDelete : true if the server should delete the queue when it is no longer in use
     * arguments : the arguments used to declare the queue
     */
    @Bean
    public Queue wmpQueue() {
        return new Queue(wmpRabbitMqProperties.getQueueName(), false);
    }

    @Bean
    public TopicExchange wmpExchange() {
        return new TopicExchange(wmpRabbitMqProperties.getExchangeName());
    }

    /**
     * Queue에 넘길 데이터 바인딩
     */
    @Bean
    public Binding wmpBinding(@Qualifier("wmpQueue") Queue queue, @Qualifier("wmpExchange") TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(wmpRabbitMqProperties.getRoutingKey());
    }

    /**
     * Json형식 변환
     */
    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
