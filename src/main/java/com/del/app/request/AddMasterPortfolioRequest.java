package com.del.app.request;

import com.del.app.dto.AlternateLenderDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.util.Date;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AddMasterPortfolioRequest {

    boolean existing;
    @NotEmpty(message = "Enter valid portfolio name")
    @Pattern(regexp="[a-zA-Z]+", message="Portfolio Name must be alphabets only")
    String portfolioName;

    @NotEmpty(message = "Enter valid lender code")
    @Pattern(regexp="\\d{2}", message="lender code must be of 2 digits")
    String lenderCode; //AA

    @NotEmpty(message = "Enter valid intermediary code")
    @Pattern(regexp="\\d{2}", message="intermediary code must be of 2 digits")
    String intermediaryCode; //BB

    @NotEmpty(message = "Enter valid portfolio number")
    @Pattern(regexp="\\d{2}", message="Portfolio Number must be of 2 digits")
    String portfolioNumber; //CC

    @NotNull(message = "Enter valid cutoff date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date cutOffDate;

    @NotNull(message = "Enter valid execution date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date executionDate;

    List<AlternateLenderDTO> alternateLenderDTOList;
    public void setPortfolioName(String portfolioName) {
        this.portfolioName = portfolioName.toUpperCase();
    }
}
