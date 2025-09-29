package com.example.todoapp.controller;

import com.example.todoapp.entity.Todo;
import com.example.todoapp.entity.User;
import com.example.todoapp.service.TodoService;
import com.example.todoapp.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/todos")
@Tag(name = "Todo API", description = "REST API for managing todos")
public class TodoRestController {
    
    @Autowired
    private TodoService todoService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    @Operation(summary = "Get all todos for current user")
    public List<Todo> getAllTodos(Authentication authentication) {
        User user = getCurrentUser(authentication);
        return todoService.getAllTodosByUser(user);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get todo by ID")
    public ResponseEntity<Todo> getTodoById(@PathVariable Long id) {
        return todoService.getTodoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    @Operation(summary = "Create new todo")
    public Todo createTodo(@RequestBody Todo todo, Authentication authentication) {
        User user = getCurrentUser(authentication);
        todo.setUser(user);
        return todoService.saveTodo(todo);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update todo")
    public ResponseEntity<Todo> updateTodo(@PathVariable Long id, 
                                          @RequestBody Todo todo,
                                          Authentication authentication) {
        User user = getCurrentUser(authentication);
        todo.setId(id);
        todo.setUser(user);
        return ResponseEntity.ok(todoService.saveTodo(todo));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete todo")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle todo completion status")
    public ResponseEntity<Todo> toggleComplete(@PathVariable Long id) {
        Todo todo = todoService.toggleComplete(id);
        return todo != null ? ResponseEntity.ok(todo) : ResponseEntity.notFound().build();
    }
    
    private User getCurrentUser(Authentication authentication) {
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
