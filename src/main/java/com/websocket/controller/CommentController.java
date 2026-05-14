package com.websocket.controller;

import com.websocket.model.Comment;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Controller
public class CommentController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    // This is exactly like @PostMapping in a REST controller, but for WebSocket messages instead of HTTP requests.
    // When a client sends a message to /app/comment (the /app prefix + /comment), Spring routes it here. The JSON body is automatically deserialized into a Comment object.
    @MessageMapping("/comment")
    // Whatever the method returns, Spring serializes it to JSON and pushes it to every client that subscribed to /topic/comments.
    // This is what makes it real-time — you don't send back to just the caller, you broadcast to all listeners.
    @SendTo("/topic/comments")
    public Comment handleComment(Comment comment) {
        comment.setTimestamp(LocalTime.now().format(FMT));
        return comment;
    }
}
