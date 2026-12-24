package br.com.marketflow.order.client;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class InternalApiClientConfiguration {

    private static final String HEADER = "X-Internal-Api-Key";

    @Bean
    public RequestInterceptor internalApiKeyInterceptor(@Value("${api.internal.key}") String apiKey) {
        return template -> template.header(HEADER, apiKey);
    }

}