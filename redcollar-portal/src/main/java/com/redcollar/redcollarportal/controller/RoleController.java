package com.redcollar.redcollarportal.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;

import java.util.List;

import com.redcollar.redcollarportal.utils.UrlMapping;
import com.redcollar.redcollarportal.service.role.IRoleService;
import com.redcollar.redcollarportal.model.Role;

@RestController
@RequestMapping(UrlMapping.ROLES)
@RequiredArgsConstructor
public class RoleController {
    private final IRoleService roleService = null;

    @GetMapping(UrlMapping.GET_ALL_ROLES)
    public List<Role> getAllRoles() {
        return roleService.getAllRoles();
    }
}
