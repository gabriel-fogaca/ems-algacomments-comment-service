package com.algaworks.algacomments.comment.api.controller;

import com.algaworks.algacomments.comment.api.client.ModerationServiceClient;
import com.algaworks.algacomments.comment.api.model.*;
import com.algaworks.algacomments.comment.domain.exception.CommentNotFoundException;
import com.algaworks.algacomments.comment.domain.exception.CommentRejectedException;
import com.algaworks.algacomments.comment.domain.model.Comment;
import com.algaworks.algacomments.comment.domain.repository.CommentRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentRepository commentRepository;

    private final ModerationServiceClient moderationServiceClient;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentOutput createComment(@Valid @RequestBody CommentInput commentInput) {
        Comment comment = Comment.builder()
                .id(UUID.randomUUID())
                .text(commentInput.getText())
                .author(commentInput.getAuthor())
                .createdAt(Instant.now())
                .build();

        ModerationInput moderationInput = ModerationInput.builder()
                .commentId(comment.getId().toString())
                .text(comment.getText())
                .commentId(comment.getId().toString())
                .build();

        ModerationOutput moderationOutput = moderationServiceClient.checkMessage(moderationInput);

        if (moderationOutput.getApproved()) {
            comment = commentRepository.save(comment);
            return toCommentOutput(comment);
        }
        else {
            throw new CommentRejectedException(moderationOutput.getReason());
        }
    }

    @GetMapping("/{id}")
    public CommentOutput getCommentById(@PathVariable UUID id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException("Comentário não encontrado"));
        return toCommentOutput(comment);
    }

    @GetMapping
    public CommentPageOutput getComments(@PageableDefault Pageable pageable) {
        Page<Comment> comments = commentRepository.findAll(pageable);

        return CommentPageOutput.builder()
                .page(comments.getNumber())
                .size(comments.getSize())
                .totalElements(comments.getTotalElements())
                .totalPages(comments.getTotalPages())
                .content(comments.getContent().stream()
                        .map(this::toCommentOutput)
                        .toList())
                .build();
    }

    private CommentOutput toCommentOutput(Comment comment) {
        return CommentOutput.builder()
                .id(comment.getId().toString())
                .text(comment.getText())
                .author(comment.getAuthor())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
