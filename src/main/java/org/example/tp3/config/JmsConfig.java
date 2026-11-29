package org.example.tp3.config;

import jakarta.jms.ConnectionFactory;
import org.springframework.boot.jms.autoconfigure.DefaultJmsListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.support.converter.JacksonJsonMessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

@Configuration
public class JmsConfig {

    @Bean
    public MessageConverter jacksonJmsMessageConverter() {

        JacksonJsonMessageConverter converter =
                new JacksonJsonMessageConverter();

        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");

        return converter;
    }

    @Bean
    public JmsTemplate queueJmsTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {

        JmsTemplate template = new JmsTemplate(connectionFactory);

        template.setMessageConverter(messageConverter);

        return template;
    }

    @Bean
    public JmsTemplate topicJmsTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {

        JmsTemplate template = new JmsTemplate(connectionFactory);

        template.setPubSubDomain(true);
        template.setMessageConverter(messageConverter);

        return template;
    }

    @Bean
    public DefaultJmsListenerContainerFactory topicListenerFactory(
            ConnectionFactory connectionFactory,
            DefaultJmsListenerContainerFactoryConfigurer configurer) {

        DefaultJmsListenerContainerFactory factory =
                new DefaultJmsListenerContainerFactory();

        configurer.configure(factory, connectionFactory);

        factory.setPubSubDomain(true);
        factory.setConcurrency("1");

        return factory;
    }
}