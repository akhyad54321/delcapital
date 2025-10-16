package com.del.app.service.serviceImpl;

import com.del.app.dto.RoleDTO;
import com.del.app.entity.Role;
import com.del.app.repository.RoleRepository;
import com.del.app.service.IRoleService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements IRoleService {
    private static final Logger logger = LogManager.getLogger(RoleServiceImpl.class);

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public List<RoleDTO> fetchAllRoles() {
        logger.info("RoleServiceImpl - Inside fetchAllRoles method");
        List<Role> userRoles = roleRepository.findAll();
        return userRoles.stream().map(role -> new RoleDTO(role.getId(),role.getRole())).collect(Collectors.toList());
    }
}
