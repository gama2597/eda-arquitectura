package com.tecsup.lms.comments.domain.model;

import com.tecsup.lms.comments.domain.event.CommentAddedEvent;
import com.tecsup.lms.comments.domain.event.CommentEditedEvent;
import com.tecsup.lms.shared.domain.event.DomainEvent;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class CourseComment {

    private String commentId;
    private String courseId;
    private String studentId;
    private String content;
    private int rating;

    // Método estático para reconstruir el objeto desde el historial
    public static CourseComment fromEvents(List<DomainEvent> events) {
        CourseComment comment = new CourseComment();
        for (DomainEvent event : events) {
            comment.apply(event);
        }
        return comment;
    }

    // Aplica cambios según el tipo de evento
    private void apply(DomainEvent event) {
        if (event instanceof CommentAddedEvent e) {
            this.commentId = e.getCommentId();
            this.courseId = e.getCourseId();
            this.studentId = e.getStudentId();
            this.content = e.getContent();
            this.rating = e.getRating();
        }
        else if (event instanceof CommentEditedEvent e) {
            this.content = e.getNewContent();
            this.rating = e.getNewRating();
        }
    }
}