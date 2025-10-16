package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DashboardPortfolioResponse {
    Long activePortfolios;
    Long inActivePortfolios;
    Long rejectedPortfolios;
    Long portfolioUploadRequest;

    public DashboardPortfolioResponse(Long activePortfolios, Long inActivePortfolios, Long rejectedPortfolios, Long portfolioUploadRequest) {
        this.activePortfolios = activePortfolios;
        this.inActivePortfolios = inActivePortfolios;
        this.rejectedPortfolios = rejectedPortfolios;
        this.portfolioUploadRequest = portfolioUploadRequest;
    }
}
