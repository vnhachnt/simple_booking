package vtrip.vtrip.booking.service.impl;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class GatewayClient {
    private final WebClient internalWebClient;
    private final WebClient externalWebClient;

    public GatewayClient(@Qualifier("internalWebClient") WebClient internalWebClient,
                         @Qualifier("externalWebClient") WebClient externalWebClient) {
        this.internalWebClient = internalWebClient;
        this.externalWebClient = externalWebClient;
    }

    public String pingInternal() {
        return internalWebClient.get().uri("/actuator/health")
                .retrieve().bodyToMono(String.class).onErrorResume(e -> Mono.just("unhealthy"))
                .block();
    }

    public String fetchExternalTime() {
        return externalWebClient.get().uri("/time")
                .retrieve().bodyToMono(String.class).onErrorResume(e -> Mono.just("unknown"))
                .block();
    }
}


