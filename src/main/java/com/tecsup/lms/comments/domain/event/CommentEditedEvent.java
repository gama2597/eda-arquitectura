package com.tecsup.lms.comments.domain.event;

import com.tecsup.lms.shared.domain.event.DomainEvent;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class CommentEditedEvent extends DomainEvent {
    private final String commentId;
    private final String newContent;
    private final int newRating;

    public CommentEditedEvent(String commentId, String newContent, int newRating) {
        super();
        this.commentId = commentId;
        this.newContent = newContent;
        this.newRating = newRating;
    }
}
