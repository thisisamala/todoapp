package com.example.todoapp.service;

import com.example.todoapp.entity.Todo;
import com.example.todoapp.entity.User;
import com.example.todoapp.entity.Priority;
import com.example.todoapp.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
    
    @Autowired
    private TodoRepository todoRepository;
    
    public List<Todo> getAllTodosByUser(User user) {
        return todoRepository.findByUser(user);
    }
    
    public List<Todo> getCompletedTodos(User user) {
        return todoRepository.findByUserAndCompleted(user, true);
    }
    
    public List<Todo> getPendingTodos(User user) {
        return todoRepository.findByUserAndCompleted(user, false);
    }
    
    public List<Todo> getTodosByPriority(User user, Priority priority) {
        return todoRepository.findByUserAndPriority(user, priority);
    }
    
    public List<Todo> getTodosSortedByDueDate(User user) {
        return todoRepository.findByUserOrderByDueDateAsc(user);
    }
    
    public Optional<Todo> getTodoById(Long id) {
        return todoRepository.findById(id);
    }
    
    public Todo saveTodo(Todo todo) {
        return todoRepository.save(todo);
    }
    
    public void deleteTodo(Long id) {
        todoRepository.deleteById(id);
    }
    
    public Todo toggleComplete(Long id) {
        Optional<Todo> todoOpt = todoRepository.findById(id);
        if (todoOpt.isPresent()) {
            Todo todo = todoOpt.get();
            todo.setCompleted(!todo.isCompleted());
            return todoRepository.save(todo);
        }
        return null;
    }
}
