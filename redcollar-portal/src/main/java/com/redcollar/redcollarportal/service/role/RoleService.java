package com.redcollar.redcollarportal.service.role;

import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.redcollar.redcollarportal.repository.RoleRepository;
import com.redcollar.redcollarportal.utils.FeedBackMessage;
import com.redcollar.redcollarportal.model.Role;

@Service
@RequiredArgsConstructor
public class RoleService implements IRoleService {
    private final RoleRepository roleRepository = null;

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public Role getRoleById(Long id) {
        return roleRepository.findById(id).orElse(null);
    }

    @Override
    public Role getRoleByName(String roleName) {
        return roleRepository.findByName(roleName).orElse(null);
    }

    @Override
    public void saveRole(Role role) {
        roleRepository.save(role);
    }

    @Override
    public Set<Role> setUserRole(String userType) {
        Set<Role> userRoles = new HashSet<>();
        try {
            roleRepository.findByName("ROLE_" + userType).ifPresent(userRoles::add);
        } catch (Exception e) {
            throw new ResourceNotFoundException(FeedBackMessage.ROLE_NOT_FOUND);
        }
        return userRoles;
    }
}
