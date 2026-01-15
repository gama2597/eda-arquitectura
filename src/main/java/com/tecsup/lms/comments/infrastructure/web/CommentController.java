package com.tecsup.lms.comments.infrastructure.web;

import com.tecsup.lms.comments.application.command.AddCommentCommand;
import com.tecsup.lms.comments.application.command.CommentCommandHandler;
import com.tecsup.lms.comments.application.command.EditCommentCommand;
import com.tecsup.lms.comments.domain.event.CommentAddedEvent;
import com.tecsup.lms.comments.domain.event.CommentEditedEvent;
import com.tecsup.lms.comments.domain.model.CourseComment;
import com.tecsup.lms.comments.infrastructure.dto.*;
import com.tecsup.lms.shared.domain.event.DomainEvent;
import com.tecsup.lms.shared.infrastructure.eventsourcing.EventStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Slf4j
public class CommentController {

    private final CommentCommandHandler commandHandler;
    private final EventStore eventStore;

    // 1. POST: Devuelve AddCommentResponse
    @PostMapping
    public ResponseEntity<AddCommentResponse> addComment(@RequestBody AddCommentRequest request) {
        AddCommentCommand command = new AddCommentCommand(
                request.getCourseId(),
                request.getStudentId(),
                request.getContent(),
                request.getRating()
        );

        String commentId = commandHandler.addCommentHandle(command);

        // Retornamos el objeto DTO en lugar del String suelto
        return ResponseEntity.ok(new AddCommentResponse(commentId));
    }

    // 2. PUT: Generalmente no necesita Response (void o 200 OK es suficiente)
    @PutMapping("/{id}")
    public ResponseEntity<Void> editComment(@PathVariable String id, @RequestBody EditCommentRequest request) {
        EditCommentCommand command = new EditCommentCommand(
                id,
                request.getContent(),
                request.getRating()
        );

        commandHandler.editCommentHandle(command);
        return ResponseEntity.ok().build();
    }

    // 3. GET: Devuelve CommentResponse (DTO) en lugar de CourseComment (Dominio)
    @GetMapping("/{id}")
    public ResponseEntity<CommentResponse> getComment(@PathVariable String id) {
        List<DomainEvent> events = eventStore.getEvents(id);
        log.info("💾 [getComment] eventos {}: ", events);

        if (events.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Reconstruimos el Dominio
        CourseComment domainObject = CourseComment.fromEvents(events);

        // Mapeamos Dominio -> DTO (Response)
        // Esto protege tu estructura interna
        CommentResponse response = new CommentResponse(
                domainObject.getCommentId(),
                domainObject.getCourseId(),
                domainObject.getStudentId(),
                domainObject.getContent(),
                domainObject.getRating()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<CommentHistoryResponse>> getCommentHistory(@PathVariable String id) {

        List<DomainEvent> events = eventStore.getEvents(id);

        if (events.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<CommentHistoryResponse> historyResponse = new ArrayList<>();

        for (DomainEvent event : events) {
            CommentHistoryResponse.CommentDetails detailsDto = null;
            String type = event.getClass().getSimpleName();

            // CASO 1: Evento de Creación
            if (event instanceof CommentAddedEvent e) {
                detailsDto = new CommentHistoryResponse.CommentDetails(
                        e.getCommentId(),
                        e.getContent(),
                        e.getRating()
                );
            }
            // CASO 2: Evento de Edición (tiene getters diferentes: getNewContent)
            else if (event instanceof CommentEditedEvent e) {
                detailsDto = new CommentHistoryResponse.CommentDetails(
                        e.getCommentId(),
                        e.getNewContent(), // Ojo: aquí tomamos el "nuevo" contenido
                        e.getNewRating()   // Ojo: aquí tomamos el "nuevo" rating
                );
            }

            // Solo agregamos si pudimos mapear los detalles correctamente
            if (detailsDto != null) {
                historyResponse.add(new CommentHistoryResponse(type, detailsDto));
            }
        }

        return ResponseEntity.ok(historyResponse);
    }
}