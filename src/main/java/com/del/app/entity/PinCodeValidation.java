package com.del.app.entity;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PinCodeValidation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String stateCode;
    String state;
    //First Two-digit PIN prefix(Min)
    String minPrefix;
    //First Two-digit PIN prefix(Max)
    String maxPrefix;
}
