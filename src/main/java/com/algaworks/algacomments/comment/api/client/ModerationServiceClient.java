package com.algaworks.algacomments.comment.api.client;


import com.algaworks.algacomments.comment.api.model.ModerationInput;
import com.algaworks.algacomments.comment.api.model.ModerationOutput;

public interface ModerationServiceClient {
    ModerationOutput checkMessage(ModerationInput moderationInput);
}
