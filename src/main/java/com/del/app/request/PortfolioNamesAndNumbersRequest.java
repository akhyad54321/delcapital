package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioNamesAndNumbersRequest {
    @NotNull(message = "Enter a valid portfolio name")
    List<@Pattern(regexp="[a-zA-Z]+", message="Portfolio name must be alphabets only") String> portfolioNames;

    @NotNull(message = "Enter a valid portfolio number")
    List<@Pattern(regexp="\\d+", message="Portfolio number must be numeric values only") String> portfolioNumbers;
}
