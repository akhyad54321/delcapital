package com.del.app.service.serviceImpl;

import com.del.app.entity.Role;
import com.del.app.entity.RolePermission;
import com.del.app.repository.PermissionRepository;
import com.del.app.repository.RolePermissionRepository;
import com.del.app.repository.RoleRepository;
import com.del.app.response.RolePermissionResponse;
import com.del.app.response.UserPermissionListResponse;
import com.del.app.service.IRolePermissionService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RolePermissionServiceImpl implements IRolePermissionService {

    private static final Logger logger = LogManager.getLogger(RolePermissionServiceImpl.class);

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public List<RolePermissionResponse> getRolePermissions() {
        logger.info("RolePermissionServiceImpl - Inside getRolePermissions method");
        List<RolePermissionResponse> rolePermissionResponseList = new ArrayList<>();
        List<Role> allRoles = roleRepository.findAll();
        for (Role role : allRoles) {
            RolePermissionResponse rolePermissionResponse = new RolePermissionResponse();
            List<UserPermissionListResponse> permissionList = new ArrayList<>();
            rolePermissionResponse.setRoleId(role.getId());
            rolePermissionResponse.setRoleName(role.getRole());

            List<RolePermission> rolePermissionList = rolePermissionRepository.findByRoleId(role.getId());
            List<Long> permissionIds = rolePermissionList.stream()
                    .map(RolePermission::getPermissionId)
                    .collect(Collectors.toList());

            for (Long pId : permissionIds) {
                UserPermissionListResponse userPermissionListResponse = new UserPermissionListResponse();
                userPermissionListResponse.setPermissionId(pId);
                userPermissionListResponse.setPermission(permissionRepository.findPermissionById(pId));
                userPermissionListResponse.setEditAccess(rolePermissionRepository.findEditAccessByPermissionIdAndRoleId(pId, role.getId()));
                permissionList.add(userPermissionListResponse);
            }
            rolePermissionResponse.setPermissionList(permissionList);
            rolePermissionResponseList.add(rolePermissionResponse);
        }
        return rolePermissionResponseList;
    }
}
