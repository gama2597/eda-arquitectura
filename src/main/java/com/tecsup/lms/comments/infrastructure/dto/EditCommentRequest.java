package com.tecsup.lms.comments.infrastructure.dto;

import lombok.Data;

@Data
public class EditCommentRequest {
    private String content;
    private int rating;
}