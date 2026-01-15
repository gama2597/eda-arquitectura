package com.tecsup.lms.comments.domain.event;

import com.tecsup.lms.shared.domain.event.DomainEvent;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class CommentAddedEvent extends DomainEvent {
    private final String commentId;
    private final String courseId;
    private final String studentId;
    private final String content;
    private final int rating;

    public CommentAddedEvent(String commentId, String courseId, String studentId, String content, int rating) {
        super();
        this.commentId = commentId;
        this.courseId = courseId;
        this.studentId = studentId;
        this.content = content;
        this.rating = rating;
    }
}
