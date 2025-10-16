package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.Digits;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RemoveAssignedPortfolioOfUserRequest {

    @NotEmpty(message = "Enter valid portfolio name")
    @Pattern(regexp="[a-zA-Z]+", message="Portfolio Name must be alphabets only")
    String portfolioName;

    @NotEmpty(message = "Enter valid portfolio number")
    @Pattern(regexp="\\d{2}", message="Portfolio Number must be of 2 digits")
    String portfolioNumber;

    @Digits(integer=6, fraction=0, message="Zipcode must be a numeric value with a maximum length of 6")
    @NotNull(message = "Enter valid Zipcode")
    Long zipcodeFrom;

    @Digits(integer=6, fraction=0, message="Zipcode must be a numeric value with a maximum length of 6")
    @NotNull(message = "Enter valid Zipcode")
    Long zipcodeTo;
}
