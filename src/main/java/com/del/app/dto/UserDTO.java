package com.del.app.dto;

import com.del.app.enums.Gender;
import com.del.app.enums.UserStatus;
import com.del.app.response.PermissionResponse;
import com.del.app.utils.CommonUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.del.app.constants.ExcelMsgConstants.NA;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserDTO {
    Long id;
    String firstname;
    String lastname;
    String fullname;
    @Enumerated(EnumType.STRING)
    Gender gender;
    Long mobileNumber;
    String countryCode;
    String email;
    String location;
    String username;
    Boolean isActive;
    Long noOfRolesAdded;
    Long roleId;
    String role;
    String parentUsername;
    Long parentUserId;
    String teamLeadUsername;
    String adminUsername;
    @Temporal(TemporalType.TIMESTAMP)
    Date dateCreated;
    @Temporal(TemporalType.TIMESTAMP)
    Date lastUpdated;
    @Enumerated(EnumType.STRING)
    UserStatus status;
    List<PermissionDTO> permissionDTOList = new ArrayList<>();
    String createdBy;
    List<PermissionResponse> permissionResponse = new ArrayList<>();
    Boolean isFirstTime;

    public UserDTO(Long id, String firstname, String lastname, Gender gender, Long mobileNumber,String countryCode, String email, String location,
                   String username, Boolean isActive, Date dateCreated, Date lastUpdated, UserStatus status, String createdBy,Boolean isFirstTime){
        this.id=id;
        this.firstname=firstname;
        this.lastname=lastname;
        this.fullname = firstname + " " + lastname;
        this.gender=gender;
        this.mobileNumber=mobileNumber;
        this.countryCode = countryCode;
        this.email=email;
        this.location=location;
        this.username=username;
        this.isActive=isActive;
        this.dateCreated=dateCreated;
        this.lastUpdated=lastUpdated;
        this.status = status;
        this.permissionDTOList=CommonUtils.getPermissionDTOByUserId(id);
        this.noOfRolesAdded = 1l;
        this.createdBy = createdBy;
        this.isFirstTime = isFirstTime;
        UserRolesDTO userRolesDTO = CommonUtils.getUserRolesDTOByUserId(id);
        this.roleId = userRolesDTO.getRoleId();
        this.parentUserId = userRolesDTO.getParentUserId();
        this.role = CommonUtils.getRoleNew(userRolesDTO.getRoleId().toString()).name();
        if (userRolesDTO.getParentUserId()==null)
            this.parentUsername = NA;
        else
            this.parentUsername = CommonUtils.getUserById(Optional.ofNullable(userRolesDTO.getParentUserId())).getUsername();
    }
}
