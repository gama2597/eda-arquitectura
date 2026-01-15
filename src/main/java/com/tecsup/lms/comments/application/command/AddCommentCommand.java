package com.tecsup.lms.comments.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AddCommentCommand {
    private final String courseId;
    private final String studentId;
    private final String content;
    private final int rating;
}