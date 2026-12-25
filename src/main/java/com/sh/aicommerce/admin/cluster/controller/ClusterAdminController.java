package com.sh.aicommerce.admin.cluster.controller;

import com.sh.aicommerce.admin.cluster.dto.ClusterAdminDto.*;
import com.sh.aicommerce.admin.cluster.service.ClusterAdminService;
import com.sh.aicommerce.admin.cluster.service.ClusterAdminService.RequestFailure;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import com.sh.aicommerce.admin.admin.service.AdminPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/clusters")
public class ClusterAdminController {
    private final ClusterAdminService service;

    @GetMapping("/evaluations")
    public Page<Run> runs(@AuthenticationPrincipal AdminPrincipal admin, @RequestParam(defaultValue = "0") int page) {
        return service.runs(admin.getId(), page);
    }

    @GetMapping("/evaluations/{id}")
    public Detail detail(@AuthenticationPrincipal AdminPrincipal admin, @PathVariable long id) {
        return service.detail(admin.getId(), id);
    }

    @GetMapping("/configs")
    public Page<Config> history(@AuthenticationPrincipal AdminPrincipal admin, @RequestParam(defaultValue = "0") int page) {
        return service.history(admin.getId(), page);
    }

    @PostMapping("/evaluations/{id}/config")
    public Config select(@AuthenticationPrincipal AdminPrincipal admin, @PathVariable long id, @RequestBody Selection selection) {
        return service.select(admin.getId(), id, selection);
    }

    @ExceptionHandler(RequestFailure.class)
    public ResponseEntity<Map<String, String>> error(RequestFailure error) {
        return ResponseEntity.status(error.status).body(Map.of("message", error.getMessage()));
    }
}
