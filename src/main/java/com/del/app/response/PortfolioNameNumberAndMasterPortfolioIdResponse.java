package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioNameNumberAndMasterPortfolioIdResponse {
    String portfolioName;
    List<PortfolioNumberAndMasterPortfolioIdResponse> portfolioNumberAndMasterPortfolioIdResponseList;
}
