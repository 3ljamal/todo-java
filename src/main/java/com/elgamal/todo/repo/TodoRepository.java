package com.elgamal.todo.repo;

import com.elgamal.todo.model.TodoItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TodoRepository extends JpaRepository<TodoItem, Long> {
    List<TodoItem> findByOwnerUsernameOrderByIdDesc(String ownerUsername);
}