package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.service.IRolePermissionService;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.del.app.constants.ReportsMsgConstants.ROLE_PERMISSIONS_FETCHED_SUCCESSFULLY;

@RestController
@RequestMapping("/v1/role-permission")
public class RolePermissionController {
    private static final Logger logger = LogManager.getLogger(RolePermissionController.class);

    @Autowired
    private IRolePermissionService rolePermissionService;
    @GetMapping("/fetch-role-permissions")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> getRolePermissions() {
        logger.info("RolePermissionServiceImpl - Inside getRolePermissions method");
        return ResponseEntityUtils.get(rolePermissionService.getRolePermissions(), ROLE_PERMISSIONS_FETCHED_SUCCESSFULLY);
    }
}
