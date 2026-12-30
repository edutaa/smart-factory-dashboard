package com.smartfactory.backend.mqtt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.MessageChannel;
import org.springframework.integration.channel.DirectChannel;

@Configuration
public class MqttChannelConfiguration {


    @Bean
    public MessageChannel mqttInputChannel() {

        return new DirectChannel();

    }

}