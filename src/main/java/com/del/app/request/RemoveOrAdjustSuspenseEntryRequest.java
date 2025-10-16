package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RemoveOrAdjustSuspenseEntryRequest {
    @NotEmpty(message = "Enter suspenseEntryId")
    String suspenseEntryId;
    @NotEmpty(message = "Enter valid reason")
    String reason;
}
