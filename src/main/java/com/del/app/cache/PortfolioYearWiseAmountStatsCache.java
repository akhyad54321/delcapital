package com.del.app.cache;

import com.del.app.entity.MasterPortfolio;
import com.del.app.entity.PaymentHistory;
import com.del.app.entity.PortLoanDetails;
import com.del.app.repository.MasterPortfolioRepository;
import com.del.app.repository.PaymentHistoryRepository;
import com.del.app.repository.PortLoanDetailsRepository;
import com.del.app.response.AmountStatisticsResponse;
import com.del.app.response.PortfolioWiseAmountStatisticsResponse;
import com.del.app.utils.CommonUtils;
import lombok.Getter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.ERROR_INVALID_TIMELINE_TYPE;

@Component
public class PortfolioYearWiseAmountStatsCache {

    private static PortLoanDetailsRepository portLoanDetailsRepository;
    private static PaymentHistoryRepository paymentHistoryRepository;
    private static MasterPortfolioRepository masterPortfolioRepository;

    @Getter // Map<portfolioName,Map<Year,Map<Month,AmountStatisticsResponse>>> --> for updating the Stats Data
    private static Map<String, Map<Year, Map<Month,AmountStatisticsResponse>>> portfolioMap = new LinkedHashMap<>();
    private static final Logger logger = LogManager.getLogger(PortfolioYearWiseAmountStatsCache.class);


    @Autowired
    public PortfolioYearWiseAmountStatsCache(PortLoanDetailsRepository portLoanDetailsRepository, PaymentHistoryRepository paymentHistoryRepository, MasterPortfolioRepository masterPortfolioRepository){
        PortfolioYearWiseAmountStatsCache.portLoanDetailsRepository = portLoanDetailsRepository;
        PortfolioYearWiseAmountStatsCache.paymentHistoryRepository = paymentHistoryRepository;
        PortfolioYearWiseAmountStatsCache.masterPortfolioRepository = masterPortfolioRepository;
    }
    public static void loadPortfolioWiseAmountStatistics() {
        List<Year> years = getYears();//current year and last three year list
        List<MasterPortfolio> masterPortfolioList = masterPortfolioRepository.findAllByYears(years.stream().map(Year::getValue).collect(Collectors.toList()));
        for (MasterPortfolio masterPortfolio : masterPortfolioList){
            Map<Year,Map<Month,AmountStatisticsResponse>> yearAndMonthMap = new LinkedHashMap<>();
            for (Year year : years){
                List<MasterPortfolio> currentYearMasterPortfolioList = masterPortfolioRepository.findAllByYears(List.of(year.getValue()));
                if(currentYearMasterPortfolioList.isEmpty()) continue;
                Map<Month,AmountStatisticsResponse> monthAndAmountStatisticMap = new LinkedHashMap<>();
                for (Month month : Month.values()){
                    List<MasterPortfolio> currentMonthMasterPortfolioList = masterPortfolioRepository.findAllByMonths(masterPortfolio.getPortfolioName(),masterPortfolio.getPortfolioNumber(),year.getValue(),month.getValue());
                    if(currentMonthMasterPortfolioList.isEmpty()) {
                        monthAndAmountStatisticMap.put(month,new AmountStatisticsResponse());
                        continue;
                    }
                    LocalDate startDate = LocalDate.of(year.getValue(),month,1);
                    LocalDate endDate = startDate.with(TemporalAdjusters.lastDayOfMonth());
                    List<PortfolioWiseAmountStatisticsResponse> portfolioWiseAmountStatisticsResponseList = portfolioWiseAmountStatisticsResponseList = PortfolioYearWiseAmountStatsCache.getPortfolioWiseAmountStatistics(startDate,endDate,masterPortfolio.getPortfolioName(),currentYearMasterPortfolioList,masterPortfolio);
                    if(!portfolioWiseAmountStatisticsResponseList.isEmpty()){
                        AmountStatisticsResponse amountStatisticsResponse = new AmountStatisticsResponse(
                                portfolioWiseAmountStatisticsResponseList.get(0).getTotalOutstandingAmount(),
                                portfolioWiseAmountStatisticsResponseList.get(0).getTotalPrincipalOutstandingAmount(),
                                portfolioWiseAmountStatisticsResponseList.get(0).getTotalAmountCollected());
                        monthAndAmountStatisticMap.put(month,amountStatisticsResponse);
                    }else {
                        monthAndAmountStatisticMap.put(month,new AmountStatisticsResponse());
                    }
                }
                yearAndMonthMap.put(year,monthAndAmountStatisticMap);
            }
            portfolioMap.put(masterPortfolio.getPortfolioName(),yearAndMonthMap);
        }
    }
    private static List<Year> getYears() {
        List<Year> years = new ArrayList<>();
        Year currentYear = Year.now();
        years.add(currentYear);
        for (int i = 1; i <= 3; i++) {
            Year lastYear = currentYear.minusYears(i);
            years.add(lastYear);
        }
        return years;
    }
    private static List<PortfolioWiseAmountStatisticsResponse> getPortfolioWiseAmountStatistics(LocalDate startDate, LocalDate endDate,String portfolioName,List<MasterPortfolio> masterPortfolioList,MasterPortfolio masterPortfolio) {
        List<PortfolioWiseAmountStatisticsResponse> portfolioWiseAmountStatisticsResponseList = new ArrayList<>();
        List<PortLoanDetails> portLoanDetailsList = portLoanDetailsRepository.findAllByPortfolioNameAndIsActive(portfolioName,Boolean.TRUE);

        Map<String, List<PortLoanDetails>> groupedByPortfolioName = new HashMap<>();
        for (PortLoanDetails detail : portLoanDetailsList) {
            groupedByPortfolioName
                    .computeIfAbsent(detail.getPortfolioName(), k -> new ArrayList<>())
                    .add(detail);
        }

        for (Map.Entry<String, List<PortLoanDetails>> entry : groupedByPortfolioName.entrySet()) {
            AmountStatisticsResponse amountStatisticsResponse = new AmountStatisticsResponse();
            List<PortLoanDetails> detailsList = entry.getValue();
            for (PortLoanDetails portLoanDetails : detailsList)
                setAmountStatisticsByTimeLineType(portLoanDetails.getId(), CommonUtils.getDate(startDate), CommonUtils.getDate(endDate), portLoanDetails, amountStatisticsResponse,masterPortfolioList);
            portfolioWiseAmountStatisticsResponseList.add(new PortfolioWiseAmountStatisticsResponse(entry.getKey(), amountStatisticsResponse.getTotalAmountCollected(), amountStatisticsResponse.getTotalAmountOutStandingOnDate(), amountStatisticsResponse.getTotalPrincipalOutStandingAmount()));
        }
        return portfolioWiseAmountStatisticsResponseList;
    }
    private static void setAmountStatisticsByTimeLineType(Long portLoanDetailsId, Date startDate, Date endDate, PortLoanDetails portLoanDetails, AmountStatisticsResponse amountStatisticsResponse,List<MasterPortfolio> masterPortfolioList) {

        List<PaymentHistory> paymentHistoryList = paymentHistoryRepository.findAllByPortLoanDetailsIdAndDateRange(portLoanDetailsId, startDate, endDate);

        if (!paymentHistoryList.isEmpty()) {
            PaymentHistory paymentHistory = paymentHistoryList.get(0);
            amountStatisticsResponse.setTotalAmountOutStandingOnDate(amountStatisticsResponse.getTotalAmountOutStandingOnDate().add(paymentHistory.getAmountOutstandingBeforePayment()));
            amountStatisticsResponse.setTotalPrincipalOutStandingAmount(amountStatisticsResponse.getTotalPrincipalOutStandingAmount().add(paymentHistory.getPrincipalOutstandingBeforePayment()));
            amountStatisticsResponse.setTotalAmountCollected(amountStatisticsResponse.getTotalAmountCollected().add(paymentHistoryList.stream().map(PaymentHistory::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add)));
        } else {
            List<String> portfolioNameList = masterPortfolioList.stream().map(MasterPortfolio::getPortfolioName).collect(Collectors.toList());
            if (portfolioNameList.contains(portLoanDetails.getPortfolioName())) {
                amountStatisticsResponse.setTotalAmountOutStandingOnDate(amountStatisticsResponse.getTotalAmountOutStandingOnDate().add(portLoanDetails.getAmountOutstandingOnDate()));
                amountStatisticsResponse.setTotalPrincipalOutStandingAmount(amountStatisticsResponse.getTotalPrincipalOutStandingAmount().add(portLoanDetails.getPrincipalOutstanding()));
                amountStatisticsResponse.setTotalAmountCollected(amountStatisticsResponse.getTotalAmountCollected().add(BigDecimal.ZERO));
            }
        }
    }
    public static Map<Month, AmountStatisticsResponse> getPortfolioMapByPortfolionameAndYear(String portfolioName, Integer year) {
        if (portfolioMap.containsKey(portfolioName)) {
            Map<Year, Map<Month, AmountStatisticsResponse>> yearAndMonthMap = portfolioMap.get(portfolioName);
            if (yearAndMonthMap.containsKey(Year.of(year))) {
                return yearAndMonthMap.get(Year.of(year));
            }
            Map<Month, AmountStatisticsResponse> monthAndAmountStatisticsMap = new LinkedHashMap<>();
            for (Month month : Month.values()) {
                monthAndAmountStatisticsMap.put(month, new AmountStatisticsResponse());
            }
            return monthAndAmountStatisticsMap;
        }
        Map<Month, AmountStatisticsResponse> monthAndAmountStatisticsMap = new LinkedHashMap<>();
        for (Month month : Month.values()) {
            monthAndAmountStatisticsMap.put(month, new AmountStatisticsResponse());
        }
        return monthAndAmountStatisticsMap;

    }
}
