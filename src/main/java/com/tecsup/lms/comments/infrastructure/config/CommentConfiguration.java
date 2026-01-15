package com.tecsup.lms.comments.infrastructure.config;

import com.tecsup.lms.comments.application.command.CommentCommandHandler;
import com.tecsup.lms.shared.infrastructure.eventsourcing.EventStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommentConfiguration {

    @Bean
    public CommentCommandHandler commentCommandHandler(EventStore eventStore) {
        return new CommentCommandHandler(eventStore);
    }
}