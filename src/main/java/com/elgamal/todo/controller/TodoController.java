package com.elgamal.todo.controller;

import com.elgamal.todo.model.TodoItem;
import com.elgamal.todo.repo.TodoRepository;
import com.elgamal.todo.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
public class TodoController {
    private final TodoRepository todos;
    private final AuthService authService;

    public TodoController(TodoRepository todos, AuthService authService) {
        this.todos = todos;
        this.authService = authService;
    }

    @PostMapping("/api/auth/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "").trim();
        String password = body.getOrDefault("password", "");
        if (username.length() < 3 || password.length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid credentials"));
        }
        authService.register(username, password);
        return ResponseEntity.ok(Map.of("status", "registered", "username", username));
    }

    @GetMapping("/api/todos")
    public List<TodoItem> list(Authentication auth) {
        return todos.findByOwnerUsernameOrderByIdDesc(auth.getName());
    }

    @PostMapping("/api/todos")
    public TodoItem create(@RequestBody Map<String, String> body, Authentication auth) {
        TodoItem item = new TodoItem();
        item.setTitle(body.getOrDefault("title", "").trim());
        item.setOwnerUsername(auth.getName());
        return todos.save(item);
    }

    @PatchMapping("/api/todos/{id}/toggle")
    public ResponseEntity<TodoItem> toggle(@PathVariable Long id, Authentication auth) {
        return todos.findById(id)
                .filter(t -> t.getOwnerUsername().equals(auth.getName()))
                .map(t -> {
                    t.setCompleted(!t.isCompleted());
                    return ResponseEntity.ok(todos.save(t));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/api/todos/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication auth) {
        return todos.findById(id)
                .filter(t -> t.getOwnerUsername().equals(auth.getName()))
                .map(t -> {
                    todos.delete(t);
                    return ResponseEntity.ok(Map.of("deleted", id));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}