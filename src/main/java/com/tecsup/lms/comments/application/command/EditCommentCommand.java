package com.tecsup.lms.comments.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EditCommentCommand {
    private final String commentId;
    private final String newContent;
    private final int newRating;
}