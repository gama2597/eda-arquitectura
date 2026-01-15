package com.tecsup.lms.comments.application.command;

import com.tecsup.lms.comments.domain.event.CommentAddedEvent;
import com.tecsup.lms.comments.domain.event.CommentEditedEvent;
import com.tecsup.lms.shared.infrastructure.eventsourcing.EventStore;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class CommentCommandHandler {

    private final EventStore eventStore;

    // Caso de uso: Agregar comentario
    public String addCommentHandle(AddCommentCommand command) {
        String commentId = UUID.randomUUID().toString();

        CommentAddedEvent event = new CommentAddedEvent(
                commentId,
                command.getCourseId(),
                command.getStudentId(),
                command.getContent(),
                command.getRating()
        );

        eventStore.save(commentId, event);
        return commentId;
    }

    // Caso de uso: Editar comentario
    public void editCommentHandle(EditCommentCommand command) {
        CommentEditedEvent event = new CommentEditedEvent(
                command.getCommentId(),
                command.getNewContent(),
                command.getNewRating()
        );

        eventStore.save(command.getCommentId(), event);
    }
}