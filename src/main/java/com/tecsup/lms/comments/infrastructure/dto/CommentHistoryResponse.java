package com.tecsup.lms.comments.infrastructure.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CommentHistoryResponse {

    private String eventType; // "CommentAddedEvent" o "CommentEditedEvent"
    private CommentDetails details; // Objeto anidado

    // Clase interna para dar formato al campo "details"
    @Data
    @AllArgsConstructor
    public static class CommentDetails {
        private String commentId;
        private String content;
        private int rating;
    }
}