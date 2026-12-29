package com.algaworks.algacomments.comment.api.controller;

import com.algaworks.algacomments.comment.api.client.ModerationServiceClient;
import com.algaworks.algacomments.comment.api.model.CommentInput;
import com.algaworks.algacomments.comment.api.model.CommentOutput;
import com.algaworks.algacomments.comment.api.model.ModerationInput;
import com.algaworks.algacomments.comment.api.model.ModerationOutput;
import com.algaworks.algacomments.comment.domain.model.Comment;
import com.algaworks.algacomments.comment.domain.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentRepository commentRepository;

    private final ModerationServiceClient sensorMonitoringClient;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentOutput createComment(@RequestBody CommentInput commentInput) {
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

        ModerationOutput moderationOutput;

        try {
            moderationOutput = sensorMonitoringClient.checkMessage(moderationInput);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
        }

        if (moderationOutput.getApproved()) {
            comment = commentRepository.save(comment);
            return toCommentOutput(comment);
        }
        else {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, moderationOutput.getReason());
        }
    }

    @GetMapping("/{id}")
    public CommentOutput getCommentById(@PathVariable UUID id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return toCommentOutput(comment);
    }

    @GetMapping
    public Page<CommentOutput> getComments(@PageableDefault Pageable pageable) {
        Page<Comment> comments = commentRepository.findAll(pageable);
        return comments.map(this::toCommentOutput);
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
