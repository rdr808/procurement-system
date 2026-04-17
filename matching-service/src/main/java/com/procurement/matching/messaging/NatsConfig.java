package com.procurement.matching.messaging;

import io.nats.client.Connection;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NatsConfig {

    @Bean
    public ConnectionFactory connectionFactory(@Value("${NATS_URL:nats://nats:4222}") String natsUrl) {
        return new ConnectionFactory(natsUrl);
    }

    @Bean(destroyMethod = "close")
    public Connection natsConnection(ConnectionFactory connectionFactory) throws IOException, InterruptedException {
        return connectionFactory.createConnection();
    }
}
