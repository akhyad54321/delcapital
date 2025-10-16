package com.del.app.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString(callSuper = true)
public class SMSGatewayResponse {

    @JsonProperty("SMSMessage")
    SMSMessage SMSMessage;

}
