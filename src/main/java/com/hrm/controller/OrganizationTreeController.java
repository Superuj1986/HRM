package com.hrm.controller;

import com.hrm.dto.DepartmentCreateRequest;
import com.hrm.model.OrganizationalTree;
import com.hrm.service.OrganizationTreeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/organization")
public class OrganizationTreeController {
    private final OrganizationTreeService organizationTreeService;

    @Autowired
    public OrganizationTreeController(OrganizationTreeService organizationTreeService) {
        this.organizationTreeService = organizationTreeService;
    }

    @GetMapping("/roots")
    public ResponseEntity<List<OrganizationalTree>> getRoots() {
        return ResponseEntity.ok(organizationTreeService.getRoots());
    }

    @GetMapping
    public ResponseEntity<List<OrganizationalTree>> getAll() {
        return ResponseEntity.ok(organizationTreeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizationalTree> getById(@PathVariable String id) {
        return ResponseEntity.ok(organizationTreeService.getById(id));
    }

    @PostMapping
    public ResponseEntity<OrganizationalTree> create(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(
                organizationTreeService.createOrganizationalTree(
                        body.get("name"),
                        body.get("code"),
                        body.get("parentId"),
                        OrganizationalTree.NodeType.valueOf(body.get("type"))
                )
        );
    }

    @PostMapping("/department-with-positions")
    public ResponseEntity<OrganizationalTree> createDepartmentWithPositions(
            @RequestBody DepartmentCreateRequest request
    ) {
        return ResponseEntity.ok(
                organizationTreeService.createDepartmentWithPosition(request)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrganizationalTree> update(
            @PathVariable String id,
            @RequestBody Map<String, String> body
    ) {
        return ResponseEntity.ok(
                organizationTreeService.update(id, body.get("name"), body.get("code"))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        organizationTreeService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/move")
    public ResponseEntity<Void> move(
            @PathVariable String id,
            @RequestBody Map<String, String> body
    ) {
        organizationTreeService.move(id, body.get("newParentId"));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/children")
    public ResponseEntity<List<OrganizationalTree>> children(@PathVariable String id) {
        return ResponseEntity.ok(organizationTreeService.getChildren(id));
    }

    @GetMapping("/{id}/descendants")
    public ResponseEntity<List<OrganizationalTree>> descendants(@PathVariable String id) {
        return ResponseEntity.ok(organizationTreeService.getDescendants(id));
    }

    @PostMapping("/cleanup-ancestors")
    public ResponseEntity<String> cleanupAncestors() {
        organizationTreeService.cleanupAncestors();
        return ResponseEntity.ok("Ancestors cleanup completed");
    }
}
