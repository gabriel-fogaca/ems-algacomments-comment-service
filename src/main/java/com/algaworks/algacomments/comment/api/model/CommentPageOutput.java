package com.algaworks.algacomments.comment.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentPageOutput {
    private List<CommentOutput> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
