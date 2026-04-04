package com.cencosud.cencopay.api_demo_client_sbif.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.context.Context;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Value("${rest-client.connect-timeout:5s}")
    private Duration connectTimeout;

    @Value("${rest-client.read-timeout:10s}")
    private Duration readTimeout;

    @Bean
    public RestClient restClient(OpenTelemetry openTelemetry) {
        var httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();

        var factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .requestFactory(factory)
                .requestInterceptor((request, body, execution) -> {
                    openTelemetry.getPropagators()
                            .getTextMapPropagator()
                            .inject(Context.current(), request.getHeaders(),
                                    (headers, key, value) -> headers.set(key, value));
                    return execution.execute(request, body);
                })
                .build();
    }
}
