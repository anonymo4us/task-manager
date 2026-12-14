package com.example.taskmanager.service;

import com.example.taskmanager.dto.request.TaskCreateRequest;
import com.example.taskmanager.dto.response.TaskResponse;
import com.example.taskmanager.exception.ResourceConflictException;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.mapper.TaskMapper;
import com.example.taskmanager.model.Project;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.specification.TaskSpecification;
import com.example.taskmanager.status.TaskStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper, ProjectRepository projectRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> findAll(TaskStatus status, UUID projectId, Pageable pageable) {
        Specification<Task> specification = Specification.unrestricted();

        if (status != null) {
            specification = specification.and(TaskSpecification.hasStatus(status));
        }

        if (projectId != null) {
            specification = specification.and(TaskSpecification.hasProjectId(projectId));
        }

        return taskRepository.findAll(specification, pageable)
                .map(taskMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
        return taskMapper.toResponse(task);
    }

    @Transactional
    public TaskResponse save(TaskCreateRequest request) {
        Project project = resolveProject(request.projectId());
        Set<User> users = resolveAssignees(request.assigneeIds());

        Task task = taskMapper.toEntity(request, project, users);
        Task savedTask = taskRepository.save(task);

        return taskMapper.toResponse(savedTask);
    }

    @Transactional
    public void deleteById(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));

        try {
            taskRepository.delete(task);
            taskRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResourceConflictException(
                    "Task " + id + " cannot be deleted because it is referenced by other resources");
        }
    }

    private Project resolveProject(UUID projectId) {
        return projectId == null
                ? null
                : projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
    }

    private Set<User> resolveAssignees(Set<UUID> assigneeIds) {
        if (assigneeIds == null || assigneeIds.isEmpty()) {
            return new HashSet<>();
        }
        List<User> users = userRepository.findAllById(assigneeIds);

        Set<UUID> foundIds = users.stream()
                .map(User::getId)
                .collect(Collectors.toSet());

        if (!foundIds.equals(assigneeIds)) {
            throw new ResourceNotFoundException("One or more users not found");
        }

        return new HashSet<>(users);
    }

    @Transactional
    public TaskResponse updateStatus(UUID taskId, TaskStatus newStatus) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));

        task.changeStatus(newStatus);
        return taskMapper.toResponse(task);
    }
}
