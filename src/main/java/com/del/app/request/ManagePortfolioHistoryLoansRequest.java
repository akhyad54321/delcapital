package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ManagePortfolioHistoryLoansRequest {
    @NotNull(message = "Enter a valid portfolio name")
    @Pattern(regexp = "[a-zA-Z]+", message = "Portfolio name must be alphabets only")
    String portfolioName;

    @NotNull(message = "Enter a valid portfolio number")
    @Pattern(regexp = "\\d+", message = "Portfolio number must be numeric values only")
    String portfolioNumber;

    @NotNull(message = "Enter a valid version")
    BigDecimal version;
}