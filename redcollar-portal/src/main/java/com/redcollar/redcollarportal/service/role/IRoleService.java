package com.redcollar.redcollarportal.service.role;

import java.util.List;
import java.util.Set;

import com.redcollar.redcollarportal.model.Role;

public interface IRoleService {
    public List<Role> getAllRoles();

    public Role getRoleById(Long id);

    public Role getRoleByName(String roleName);

    public void saveRole(Role role);

    public Set<Role> setUserRole(String userType);
}
