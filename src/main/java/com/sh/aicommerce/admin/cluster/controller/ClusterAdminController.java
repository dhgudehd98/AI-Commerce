package com.sh.aicommerce.admin.cluster.controller;

import com.sh.aicommerce.admin.cluster.dto.ClusterAdminDto.*;
import com.sh.aicommerce.admin.cluster.service.ClusterAdminService;
import com.sh.aicommerce.admin.cluster.service.ClusterAdminService.RequestFailure;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class ClusterAdminController {
    private final ClusterAdminService service;

    private Long memberId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof Long id ? id : null;
    }

    @GetMapping("/cluster-evaluation")
    public String screen(Model model, HttpServletRequest request) {
        model.addAttribute("clusterPreview", LocalClusterPreviewFilter.localRequest(request));
        return "admin/cluster/evaluation";
    }

    @GetMapping("/clusters/evaluations")
    @ResponseBody
    public Page<Run> runs(@RequestParam(defaultValue = "0") int page) {
        return service.runs(memberId(), page);
    }

    @GetMapping("/clusters/evaluations/{id}")
    @ResponseBody
    public Detail detail(@PathVariable long id) {
        return service.detail(memberId(), id);
    }

    @GetMapping("/clusters/configs")
    @ResponseBody
    public Page<Config> history(@RequestParam(defaultValue = "0") int page) {
        return service.history(memberId(), page);
    }

    @PostMapping("/clusters/evaluations/{id}/config")
    @ResponseBody
    public Config select(@PathVariable long id, @RequestBody Selection selection) {
        return service.select(memberId(), id, selection);
    }

    @ExceptionHandler(RequestFailure.class)
    public ResponseEntity<Map<String,String>> error(RequestFailure error) {
        return ResponseEntity.status(error.status).body(Map.of("message", error.getMessage()));
    }
}
