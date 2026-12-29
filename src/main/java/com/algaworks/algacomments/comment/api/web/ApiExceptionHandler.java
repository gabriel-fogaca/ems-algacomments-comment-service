package com.algaworks.algacomments.comment.api.web;

import com.algaworks.algacomments.comment.api.client.ModerationServiceClientBadGatewayException;
import com.algaworks.algacomments.comment.api.model.ApiError;
import com.algaworks.algacomments.comment.domain.exception.CommentNotFoundException;
import com.algaworks.algacomments.comment.domain.exception.CommentRejectedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.nio.channels.ClosedChannelException;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {

    @ExceptionHandler({
            SocketTimeoutException.class,
            ConnectException.class,
            ClosedChannelException.class
    })
    public ResponseEntity<ApiError> handleGatewayTimeout(IOException e) {
        log.error("Timeout na comunicação com o ModerationService", e);
        return buildResponse(HttpStatus.GATEWAY_TIMEOUT, e.getMessage());
    }

    @ExceptionHandler(ModerationServiceClientBadGatewayException.class)
    public ResponseEntity<ApiError> handleBadGateway(ModerationServiceClientBadGatewayException e) {
        log.error("Erro retornado pelo ModerationService", e);
        return buildResponse(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    @ExceptionHandler(CommentRejectedException.class)
    public ResponseEntity<ApiError> handleRejectedComment(CommentRejectedException e) {
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(CommentNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFoundComment(CommentNotFoundException e) {
        return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }


    private ResponseEntity<ApiError> buildResponse(HttpStatus status,String message) {
        ApiError body = ApiError.builder()
                .message(message)
                .errorCode(status.toString())
                .timestamp(OffsetDateTime.now(ZoneId.systemDefault()))
                .build();

        return ResponseEntity.status(status).body(body);
    }
}
