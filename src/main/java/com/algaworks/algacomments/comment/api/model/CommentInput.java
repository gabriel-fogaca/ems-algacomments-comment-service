package com.algaworks.algacomments.comment.api.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentInput {
    @NotBlank
    private String text;
    @NotBlank
    private String author;
}
