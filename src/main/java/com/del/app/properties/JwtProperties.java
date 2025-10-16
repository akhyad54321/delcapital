package com.del.app.properties;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@Validated
@ConfigurationProperties("delcapital.jwt")
public class JwtProperties {
    @NotEmpty
    private String secretKey;
    @NotNull
    private Long expiryTime;
    @NotNull
    private Long refreshExpiryTime;
}
