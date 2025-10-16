package com.del.app.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotEmpty;

@Data
@Validated
@ConfigurationProperties("delcapital.del-loans")
@Component
public class DelLoansProperties {
    @NotEmpty
    private String originalLender;
}
