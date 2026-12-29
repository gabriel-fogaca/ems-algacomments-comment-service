package com.algaworks.algacomments.comment.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentOutput {
    private String id;
    private String text;
    private String author;
    private Instant createdAt;
}
