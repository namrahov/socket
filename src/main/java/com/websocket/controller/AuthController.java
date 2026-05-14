package com.websocket.controller;

import com.websocket.dto.LoginRequest;
import com.websocket.dto.LoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AuthController {

    // Mock users — no database
    private static final Map<String, String> USERS = Map.of(
        "alice", "password123",
        "bob",   "password456"
    );

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String stored = USERS.get(request.getUsername());
        if (stored != null && stored.equals(request.getPassword())) {
            return ResponseEntity.ok(new LoginResponse(request.getUsername()));
        }
        return ResponseEntity.status(401).body("Invalid credentials");
    }
}
