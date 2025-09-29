package com.example.todoapp.controller;

import com.example.todoapp.entity.Todo;
import com.example.todoapp.entity.User;
import com.example.todoapp.entity.Priority;
import com.example.todoapp.service.TodoService;
import com.example.todoapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@Controller
@RequestMapping("/todos")
public class TodoController {
    
    @Autowired
    private TodoService todoService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public String listTodos(Model model, Authentication authentication,
                           @RequestParam(required = false) String filter) {
        User user = getCurrentUser(authentication);
        
        if (filter != null) {
            switch (filter) {
                case "completed":
                    model.addAttribute("todos", todoService.getCompletedTodos(user));
                    break;
                case "pending":
                    model.addAttribute("todos", todoService.getPendingTodos(user));
                    break;
                default:
                    model.addAttribute("todos", todoService.getAllTodosByUser(user));
            }
        } else {
            model.addAttribute("todos", todoService.getAllTodosByUser(user));
        }
        
        model.addAttribute("priorities", Priority.values());
        return "todos/list";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("todo", new Todo());
        model.addAttribute("priorities", Priority.values());
        return "todos/form";
    }
    
    @PostMapping
    public String createTodo(@Valid @ModelAttribute Todo todo, 
                            BindingResult result,
                            Authentication authentication,
                            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("priorities", Priority.values());
            return "todos/form";
        }
        
        User user = getCurrentUser(authentication);
        todo.setUser(user);
        todoService.saveTodo(todo);
        return "redirect:/todos";
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Todo> todo = todoService.getTodoById(id);
        if (todo.isPresent()) {
            model.addAttribute("todo", todo.get());
            model.addAttribute("priorities", Priority.values());
            return "todos/form";
        }
        return "redirect:/todos";
    }
    
    @PostMapping("/{id}")
    public String updateTodo(@PathVariable Long id, 
                            @Valid @ModelAttribute Todo todo,
                            BindingResult result,
                            Authentication authentication,
                            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("priorities", Priority.values());
            return "todos/form";
        }
        
        User user = getCurrentUser(authentication);
        todo.setId(id);
        todo.setUser(user);
        todoService.saveTodo(todo);
        return "redirect:/todos";
    }
    
    @GetMapping("/{id}/toggle")
    public String toggleComplete(@PathVariable Long id) {
        todoService.toggleComplete(id);
        return "redirect:/todos";
    }
    
    @GetMapping("/{id}/delete")
    public String deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return "redirect:/todos";
    }
    
    private User getCurrentUser(Authentication authentication) {
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
