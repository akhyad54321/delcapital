package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.service.IRoleService;
import com.del.app.utils.ResponseEntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.del.app.constants.GeneralMsgConstants.MSG_MSG_ROLE_FETCHED_SUCCESSFULLY;

@RestController
@RequestMapping("/v1/role")
public class RoleController {

    @Autowired
    private IRoleService roleService;

    @GetMapping("/fetch-all")
    public ResponseEntity<ResponseDTO> fetchAllRoles() {
        return ResponseEntityUtils.get(roleService.fetchAllRoles(), MSG_MSG_ROLE_FETCHED_SUCCESSFULLY);
    }
}
