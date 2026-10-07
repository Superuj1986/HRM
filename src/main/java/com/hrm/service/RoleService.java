package com.hrm.service;

import com.hrm.model.Role;
import com.hrm.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;



@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    public Role createRole(Role role) {
        return roleRepository.save(role);
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Optional<Role> getRoleById(String id) {
        return roleRepository.findById(id);
    }

    public Role updateRole(String id, Role updatedRole) {
        return roleRepository.findById(id).map(role -> {
            if (updatedRole.getName() != null) {
                role.setName(updatedRole.getName());
            }
            if (updatedRole.getPermissions() != null) {
                role.setPermissions(updatedRole.getPermissions());
            }
            return roleRepository.save(role);
        }).orElseThrow(() -> new RuntimeException("Role not found"));
    }

    public void deleteRole(String id) {
        roleRepository.deleteById(id);
    }
}
