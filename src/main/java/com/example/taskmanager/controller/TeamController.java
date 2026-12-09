package com.example.taskmanager.controller;

import com.example.taskmanager.dto.request.TeamCreateRequest;
import com.example.taskmanager.dto.response.TeamResponse;
import com.example.taskmanager.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping
    public List<TeamResponse> findAll() {
        return teamService.findAll();
    }

    @GetMapping("/{id}")
    public TeamResponse findById(@PathVariable UUID id) {
        return teamService.findById(id);
    }

    @PostMapping
    public ResponseEntity<TeamResponse> save(
            @Valid @RequestBody TeamCreateRequest request) {
        TeamResponse response = teamService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        teamService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
