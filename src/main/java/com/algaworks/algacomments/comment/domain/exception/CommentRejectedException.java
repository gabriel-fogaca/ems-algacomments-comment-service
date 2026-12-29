package com.algaworks.algacomments.comment.domain.exception;

public class CommentRejectedException extends RuntimeException {
    public CommentRejectedException(String message) {
        super(message);
    }
}
