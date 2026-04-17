package com.procurement.matching.messaging;

import io.nats.client.Connection;
import io.nats.client.Nats;
import io.nats.client.Options;
import java.io.IOException;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConnectionFactory {
    private static final Logger log = LoggerFactory.getLogger(ConnectionFactory.class);
    private static final int MAX_RETRIES = 5;
    private static final Duration RETRY_INTERVAL = Duration.ofSeconds(3);

    private final String natsUrl;

    public ConnectionFactory(String natsUrl) {
        this.natsUrl = natsUrl;
    }

    public Connection createConnection() throws IOException, InterruptedException {
        Options options = new Options.Builder()
                .server(natsUrl)
                .connectionTimeout(Duration.ofSeconds(5))
                .build();
        IOException lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return Nats.connect(options);
            } catch (IOException ex) {
                lastException = ex;
                log.warn("Failed to connect to NATS (attempt {}/{}): {}", attempt, MAX_RETRIES, ex.getMessage());
                if (attempt < MAX_RETRIES) {
                    Thread.sleep(RETRY_INTERVAL.toMillis());
                }
            }
        }

        throw new IOException("Unable to connect to NATS after " + MAX_RETRIES + " attempts", lastException);
    }
}
