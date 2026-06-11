package com.taskmanager.controller;

import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.PagedResponse;
import com.taskmanager.dto.response.TaskResponse;
import com.taskmanager.entity.Task.Priority;
import com.taskmanager.entity.Task.Status;
import com.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Admin", description = "Admin-only endpoints")
public class AdminController {

    private final TaskService taskService;

    @GetMapping("/tasks")
    @Operation(summary = "Get all tasks across all users (admin only)")
    public ResponseEntity<ApiResponse<PagedResponse<TaskResponse>>> getAllTasks(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PagedResponse<TaskResponse> tasks = taskService.getAllTasks(
                status, priority, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }

    @DeleteMapping("/tasks/{id}")
    @Operation(summary = "Delete any task (admin only)")
    public ResponseEntity<ApiResponse<Void>> adminDeleteTask(@PathVariable Long id) {
        taskService.adminDeleteTask(id);
        return ResponseEntity.ok(ApiResponse.success("Task deleted by admin", null));
    }
}
