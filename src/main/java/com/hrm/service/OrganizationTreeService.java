package com.hrm.service;

import com.hrm.dto.DepartmentCreateRequest;
import com.hrm.dto.PositionCreateRequest;
import com.hrm.model.OrganizationalTree;
import com.hrm.repository.OrganizationTreeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrganizationTreeService {
    private final OrganizationTreeRepository organizationTreeRepository;

    @Autowired
    public OrganizationTreeService(OrganizationTreeRepository organizationTreeRepository) {
        this.organizationTreeRepository = organizationTreeRepository;
    }
    public OrganizationalTree createOrganizationalTree(String name, String code, String parentId, OrganizationalTree.NodeType type) {
        OrganizationalTree node = new OrganizationalTree();
        node.setName(name);
        node.setCode(code);
        node.setType(type);
        node.setParentId(parentId);
        node.setStatus(OrganizationalTree.PositionStatus.ACTIVE);
        node.setCreatedAt(LocalDateTime.now());
        node.setUpdatedAt(LocalDateTime.now());

        buildPathAndAncestors(node, parentId);

        return organizationTreeRepository.save(node);
    }
    public OrganizationalTree createDepartmentWithPosition(DepartmentCreateRequest request) {
        OrganizationalTree department = createOrganizationalTree(
                request.getDepartmentName(),
                request.getDepartmentCode(),
                request.getParentId(),
                OrganizationalTree.NodeType.DEPARTMENT
        );
        if (request.getPositions() != null) {
            for (PositionCreateRequest pos : request.getPositions()) {
                createOrganizationalTree(
                        pos.getName(),
                        pos.getCode(),
                        department.getId(),
                        OrganizationalTree.NodeType.POSITION
                );
            }
        }
        return department;
    }
    public OrganizationalTree getById(String id) {
        return organizationTreeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Node not found: " + id));
    }
    public List<OrganizationalTree> getRoots() {
        return organizationTreeRepository.findRoots();
    }

    public List<OrganizationalTree> getChildren(String parentId) {
        return organizationTreeRepository.findByParentId(parentId);
    }

    public List<OrganizationalTree> getDescendants(String id) {
        return organizationTreeRepository.findDescendants(id);
    }

    public List<OrganizationalTree> getAll() {
        return organizationTreeRepository.findAll();
    }

    public OrganizationalTree update(String id, String name, String code) {
        OrganizationalTree node = getById(id);
        node.setName(name);
        node.setCode(code);
        node.setUpdatedAt(LocalDateTime.now());
        rebuildSubtree(node);

        return organizationTreeRepository.save(node);
    }

    public void delete(String id) {
        long childCount = organizationTreeRepository.countByParentId(id);
        if (childCount > 0) {
            throw new IllegalStateException("Cannot delete node with children");
        }
        organizationTreeRepository.deleteById(id);
    }

    public void move(String id, String newParentId) {
        OrganizationalTree node = getById(id);

        node.setParentId(newParentId);
        buildPathAndAncestors(node, newParentId);
        node.setUpdatedAt(LocalDateTime.now());

        organizationTreeRepository.save(node);

        rebuildSubtree(node);
    }
    private void buildPathAndAncestors(OrganizationalTree node, String parentId) {
        if (parentId == null || parentId.isBlank()) {
            node.setPath("/" + node.getCode());
            node.setAncestors(new ArrayList<>());
            return;
        }

        OrganizationalTree parent = getById(parentId);

        node.setPath(parent.getPath() + "/" + node.getCode());

        List<String> ancestors = new ArrayList<>();
        // Chỉ thêm ancestors không rỗng từ parent
        if (parent.getAncestors() != null) {
            for (String ancestorId : parent.getAncestors()) {
                if (ancestorId != null && !ancestorId.isBlank()) {
                    ancestors.add(ancestorId);
                }
            }
        }
        // Chỉ thêm parentId nếu không rỗng
        if (parentId != null && !parentId.isBlank()) {
            ancestors.add(parentId);
        }
        node.setAncestors(ancestors);
    }

    private void rebuildSubtree(OrganizationalTree parent) {
        List<OrganizationalTree> descendants = organizationTreeRepository.findDescendants(parent.getId());

        for (OrganizationalTree child : descendants) {
            buildPathAndAncestors(child, child.getParentId());
            child.setUpdatedAt(LocalDateTime.now());
        }

        if (!descendants.isEmpty()) {
            organizationTreeRepository.saveAll(descendants);
        }
    }

    // Method để làm sạch dữ liệu ancestors có chuỗi rỗng
    public void cleanupAncestors() {
        List<OrganizationalTree> allNodes = organizationTreeRepository.findAll();
        boolean hasChanges = false;
        
        for (OrganizationalTree node : allNodes) {
            if (node.getAncestors() != null) {
                List<String> cleanAncestors = new ArrayList<>();
                for (String ancestorId : node.getAncestors()) {
                    if (ancestorId != null && !ancestorId.isBlank()) {
                        cleanAncestors.add(ancestorId);
                    }
                }
                if (cleanAncestors.size() != node.getAncestors().size()) {
                    node.setAncestors(cleanAncestors);
                    hasChanges = true;
                }
            }
        }
        
        if (hasChanges) {
            organizationTreeRepository.saveAll(allNodes);
        }
    }
}
