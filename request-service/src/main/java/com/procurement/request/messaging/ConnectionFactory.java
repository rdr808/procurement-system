package com.procurement.request.messaging;

import io.nats.client.Connection;
import io.nats.client.Nats;
import io.nats.client.Options;
import java.io.IOException;
import java.time.Duration;

public class ConnectionFactory {

    private final String natsUrl;

    public ConnectionFactory(String natsUrl) {
        this.natsUrl = natsUrl;
    }

    public Connection createConnection() throws IOException, InterruptedException {
        Options options = new Options.Builder()
                .server(natsUrl)
                .connectionTimeout(Duration.ofSeconds(5))
                .build();
        return Nats.connect(options);
    }
}
