package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.model.Task;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskCreateRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Status is required")
    private Task.Status status;

    public @NotBlank(message = "Title is required") String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public @NotNull(message = "Status is required") Task.Status getStatus() {
        return status;
    }
    public void setTitle(@NotBlank(message = "Title is required") String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(@NotNull(message = "Status is required") Task.Status status) {
        this.status = status;
    }
}

