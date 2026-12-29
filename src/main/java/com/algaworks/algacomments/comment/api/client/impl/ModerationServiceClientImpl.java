package com.algaworks.algacomments.comment.api.client.impl;

import com.algaworks.algacomments.comment.api.client.ModerationServiceClient;
import com.algaworks.algacomments.comment.api.client.ModerationServiceClientBadGatewayException;
import com.algaworks.algacomments.comment.api.model.ModerationOutput;
import com.algaworks.algacomments.comment.api.model.ModerationInput;
import org.springframework.beans.factory.annotation.Value;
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

    public ModerationServiceClientImpl(
            RestClient.Builder builder,
            @Value("${client.moderation-service.base-url}") String baseUrl) {
       this.restClient = builder.baseUrl(baseUrl)
                            .requestFactory(generateClientHttpRequestFactory())
                            .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                                throw new ModerationServiceClientBadGatewayException("O serviço de moderação retornou uma resposta inválida.");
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
