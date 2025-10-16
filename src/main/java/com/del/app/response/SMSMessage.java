package com.del.app.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class SMSMessage {

    @JsonProperty("Sid")
    String sid;
    @JsonProperty("AccountSid")
    String accountSid;
    @JsonProperty("From")
    String from;
    @JsonProperty("To")
    String to;
    @JsonProperty("DateCreated")
    String dateCreated;
    @JsonProperty("DateUpdated")
    String dateUpdated;
    @JsonProperty("DateSent")
    String dateSent;
    @JsonProperty("Body")
    String body;
    @JsonProperty("Direction")
    String direction;
    @JsonProperty("Uri")
    String uri;
    @JsonProperty("ApiVersion")
    String apiVersion;
    @JsonProperty("Price")
    String price;
    @JsonProperty("Status")
    String status;
    @JsonProperty("SmsUnits")
    String smsUnits;
    @JsonProperty("DetailedStatusCode")
    String detailedStatusCode;
    @JsonProperty("DetailedStatus")
    String detailedStatus;

}
