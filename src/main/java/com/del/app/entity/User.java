package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.UserDTO;
import com.del.app.enums.Gender;
import com.del.app.enums.UserStatus;
import com.del.app.utils.CommonUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "\"user\"")
@Entity
public class User extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(length = 255)
    String firstname;
    @Column(length = 255)
    String lastname;
    @Enumerated(EnumType.STRING)
    Gender gender;
    Long mobileNumber;
    String countryCode;
    String email;
    String location;
    @Column(length = 255)
    String username;
    String password;
    Boolean isActive = Boolean.TRUE;
    @Enumerated(EnumType.STRING)
    UserStatus status;
    Boolean isFirstTime;

    public User(String firstname, String lastname, Gender gender, Long mobileNumber, String countryCode, String email, String location, String username, String password, UserStatus status, Boolean isFirstTime) {
        super();
        this.firstname = firstname;
        this.lastname = lastname;
        this.gender = gender;
        this.mobileNumber = mobileNumber;
        this.countryCode = countryCode;
        this.email = email;
        this.location = location;
        this.username = username;
        this.password = password;
        this.status = status;
        this.isFirstTime = isFirstTime;
    }

    public UserDTO getUserDTO() {
        return new UserDTO(id, firstname, lastname, gender, mobileNumber, countryCode,email, location, username, isActive, creationDate, lastModifiedDate, status, CommonUtils.getUsername(createdBy),isFirstTime);
    }
}

