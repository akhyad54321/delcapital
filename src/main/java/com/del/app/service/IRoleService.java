package com.del.app.service;

import com.del.app.dto.RoleDTO;

import java.util.List;

public interface IRoleService {
    List<RoleDTO> fetchAllRoles();
}
