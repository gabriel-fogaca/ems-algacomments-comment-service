package com.algaworks.algacomments.comment.api.client.impl;

import com.algaworks.algacomments.comment.api.client.ModerationServiceClient;
import com.algaworks.algacomments.comment.api.client.ModerationServiceClientBadGatewayException;
import com.algaworks.algacomments.comment.api.model.ModerationOutput;
import com.algaworks.algacomments.comment.api.model.ModerationInput;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Component
public class ModerationServiceClientImpl implements ModerationServiceClient {

    private final RestClient restClient;

    public ModerationServiceClientImpl(RestClient.Builder builder) {
       this.restClient = builder.baseUrl("http://localhost:8080")
                            .requestFactory(generateClientHttpRequestFactory())
                            .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                                throw new ModerationServiceClientBadGatewayException();
                            })
                            .build();
    }

    private ClientHttpRequestFactory generateClientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setReadTimeout(Duration.ofSeconds(5));
        factory.setConnectTimeout(Duration.ofSeconds(5));
        return factory;
    }

    @Override
    public ModerationOutput checkMessage(ModerationInput moderationInput) {
        return restClient.post()
                .uri("/api/moderate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(moderationInput)
                .retrieve()
                .body(ModerationOutput.class);
    }
}
