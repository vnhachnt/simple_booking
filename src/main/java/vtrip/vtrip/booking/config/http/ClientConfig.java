package vtrip.vtrip.booking.config.http;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Configuration
public class ClientConfig {

    @Bean(name = "internalWebClient")
    public WebClient internalWebClient(
            @Value("${clients.internal.base-url:http://localhost:8080}") String baseUrl,
            @Value("${clients.timeouts.connect-ms:2000}") long connectMs,
            @Value("${clients.timeouts.read-ms:5000}") long readMs
    ) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(readMs));

        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .baseUrl(baseUrl)
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(c -> c.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                        .build())
                .build();
    }

    @Bean(name = "externalWebClient")
    public WebClient externalWebClient(
            @Value("${clients.external.base-url:https://example.com}") String baseUrl,
            @Value("${clients.timeouts.connect-ms:2000}") long connectMs,
            @Value("${clients.timeouts.read-ms:5000}") long readMs
    ) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(readMs));

        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .baseUrl(baseUrl)
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(c -> c.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                        .build())
                .build();
    }
}


