package com.del.app.entity;

import com.del.app.audit.Auditable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "access_token", indexes = {@Index(name = "delcapital_token_index", columnList = "token")})
public class AccessToken extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "token", length = 500)
    String token;

    Long userId;

    Boolean isValid = Boolean.TRUE;

    LocalDateTime logoutAt;

    public AccessToken(String token, Long userId) {
        this.token = token;
        this.userId = userId;
    }

    public AccessToken(String token, Boolean isValid) {
        this.token = token;
        this.isValid = isValid;
    }
}
