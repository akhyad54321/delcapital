package com.del.app.request;

import com.del.app.dto.AlternateLenderDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EditMasterPortfolioRequest {

    @NotNull(message = "Enter valid Status")
    boolean isActive;

    @NotNull(message = "Enter valid date Format")
    Date cutOffDate;

    @NotNull(message = "Enter valid date Format")
    Date executionDate;

    List<AlternateLenderDTO> alternateLenderDTOList;
}
