package com.sh.aicommerce.admin.cluster.controller;

import com.sh.aicommerce.admin.cluster.dto.ClusterAdminDto.*;
import com.sh.aicommerce.admin.cluster.service.ClusterAdminService;
import com.sh.aicommerce.admin.cluster.service.ClusterAdminService.RequestFailure;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/clusters")
public class ClusterAdminController {
    private final ClusterAdminService service;

    private Long memberId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
//        return auth != null && auth.getPrincipal() instanceof Long id ? id : null;
        return 3L;
    }


    @GetMapping("/evaluations")
    public Page<Run> runs(@RequestParam(defaultValue = "0") int page) {
        return service.runs(memberId(), page);
    }

    @GetMapping("/evaluations/{id}")
    public Detail detail(@PathVariable long id) {
        return service.detail(memberId(), id);
    }

    @GetMapping("/configs")
    public Page<Config> history(@RequestParam(defaultValue = "0") int page) {
        return service.history(memberId(), page);
    }

    @PostMapping("/evaluations/{id}/config")
    public Config select(@PathVariable long id, @RequestBody Selection selection) {
        return service.select(memberId(), id, selection);
    }

    @ExceptionHandler(RequestFailure.class)
    public ResponseEntity<Map<String, String>> error(RequestFailure error) {
        return ResponseEntity.status(error.status).body(Map.of("message", error.getMessage()));
    }
}
