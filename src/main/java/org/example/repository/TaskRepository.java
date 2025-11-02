package org.example.repository;

import org.example.model.Task;
import org.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    List<Task> findByOwner(User owner);
    List<Task> findByStatus(Task.Status status);
    List<Task> findByOwnerAndStatus(User owner, Task.Status status);
    List<Task> findByOwnerIn(List<User> owners);
    List<Task> findByOwnerInAndStatus(List<User> owners, Task.Status status);
}

