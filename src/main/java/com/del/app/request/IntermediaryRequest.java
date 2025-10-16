package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IntermediaryRequest {
    @NotEmpty(message = "Enter valid intermediary name")
    @Pattern(regexp="[a-zA-Z]+", message="Intermediary Name must be alphabets only")
    String intermediaryName;
    @NotEmpty(message = "Enter valid intermediary code")
    @Pattern(regexp="\\d{2}", message="Intermediary code must be of 2 digits")
    String intermediaryCode;
}
