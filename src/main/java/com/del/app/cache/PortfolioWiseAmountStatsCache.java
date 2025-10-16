package com.del.app.cache;

import com.del.app.entity.PaymentHistory;
import com.del.app.entity.PortLoanDetails;
import com.del.app.enums.TimeLineType;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.repository.PaymentHistoryRepository;
import com.del.app.repository.PortLoanDetailsRepository;
import com.del.app.response.AmountStatisticsResponse;
import com.del.app.response.PortfolioWiseAmountStatisticsResponse;
import com.del.app.utils.CommonUtils;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

import static com.del.app.constants.ErrorMsgConstants.ERROR_INVALID_TIMELINE_TYPE;

@Component
public class PortfolioWiseAmountStatsCache {

    private static PortLoanDetailsRepository portLoanDetailsRepository;
    private static PaymentHistoryRepository paymentHistoryRepository;

    @Getter // Map<portfolioName,Map<TimelineType,AmountStatisticsResponse>> --> for updating the Stats Data
    private static Map<String, Map<TimeLineType, AmountStatisticsResponse>> portfolioMap = new LinkedHashMap<>();

    @Getter // Map<TimeLineType, Map<portfolioName, AmountStatisticsResponse>> --> for Fetching the Stats Data
    private static Map<TimeLineType, Map<String, AmountStatisticsResponse>> portfolioTimeLineMap = new LinkedHashMap<>();

    @Autowired
    public PortfolioWiseAmountStatsCache(PortLoanDetailsRepository portLoanDetailsRepository, PaymentHistoryRepository paymentHistoryRepository){
        PortfolioWiseAmountStatsCache.portLoanDetailsRepository = portLoanDetailsRepository;
        PortfolioWiseAmountStatsCache.paymentHistoryRepository = paymentHistoryRepository;
    }

    private static void updatePortfolioMap(Map<String, Map<TimeLineType, AmountStatisticsResponse>> portfolioMap,String portfolioName) {
        PortfolioWiseAmountStatsCache.portfolioMap = portfolioMap;
        updatePortfolioTimeLineMap(portfolioName);
    }

    public static void loadPortfolioWiseAmountStatistics() {

        for (TimeLineType timeLineType : TimeLineType.values()) {
            List<PortfolioWiseAmountStatisticsResponse> amountStatisticsResponseList = fetchPortfolioWiseAmountStatistics(timeLineType, Boolean.FALSE, null);

            for (PortfolioWiseAmountStatisticsResponse response : amountStatisticsResponseList) {
                String portfolioName = response.getPortfolioName();

                Map<TimeLineType, AmountStatisticsResponse> portfolioTimeLineMap = portfolioMap.computeIfAbsent(portfolioName, k -> new LinkedHashMap<>());

                portfolioTimeLineMap.put(timeLineType, new AmountStatisticsResponse(response.getTotalOutstandingAmount(), response.getTotalPrincipalOutstandingAmount(), response.getTotalAmountCollected()));
            }
        }
        setPortfolioTimeLineMap();
    }

    @Async(value = "asyncTaskExecutor")
    public static void setUpdatedAmountStatistics(String portfolioName) {

        Map<TimeLineType, AmountStatisticsResponse> timeLineMap = portfolioMap.get(portfolioName);
        if (timeLineMap == null)
            timeLineMap = new LinkedHashMap<>();

        for (TimeLineType timeLineType : TimeLineType.values()) {
            List<PortfolioWiseAmountStatisticsResponse> portfolioWiseAmountStatisticsResponseList = fetchPortfolioWiseAmountStatistics(timeLineType, Boolean.TRUE, portfolioName);

            if (!portfolioWiseAmountStatisticsResponseList.isEmpty()) {
                PortfolioWiseAmountStatisticsResponse response = portfolioWiseAmountStatisticsResponseList.get(0);
                timeLineMap.put(timeLineType, new AmountStatisticsResponse(response.getTotalOutstandingAmount(),
                        response.getTotalPrincipalOutstandingAmount(), response.getTotalAmountCollected()));
            }
        }
        portfolioMap.put(portfolioName, timeLineMap);
        updatePortfolioMap(portfolioMap, portfolioName);
        PortfolioYearWiseAmountStatsCache.loadPortfolioWiseAmountStatistics();
    }
/**
   umesh look into this method casing delay in payment Upload
 **/
    private static List<PortfolioWiseAmountStatisticsResponse> fetchPortfolioWiseAmountStatistics(TimeLineType timeLineType, Boolean forRefreshCache, String portfolioName) {

        if (timeLineType == null)
            throw new NotFoundException(ERROR_INVALID_TIMELINE_TYPE);

        LocalDate today = LocalDate.now();
        LocalDate startOfCurrentMonth = today.with(TemporalAdjusters.firstDayOfMonth());

        LocalDate startDate = null;
        LocalDate endDate = null;

        if (timeLineType.equals(TimeLineType.CURRENT_MONTH)) {
            LocalDate endOfCurrentMonth = today.with(TemporalAdjusters.lastDayOfMonth());
            startDate = startOfCurrentMonth;
            endDate = endOfCurrentMonth;
        } else if (timeLineType.equals(TimeLineType.LAST_SIX_MONTH)) {
            LocalDate startOfSixMonthsAgo = startOfCurrentMonth.minusMonths(6);
            LocalDate endOfSixMonthsAgo = startOfCurrentMonth.minusDays(1);
            startDate = startOfSixMonthsAgo;
            endDate = endOfSixMonthsAgo;
        } else if (timeLineType.equals(TimeLineType.LAST_TWELVE_MONTH)) {
            LocalDate startOfTwelveMonthsAgo = startOfCurrentMonth.minusMonths(12);
            LocalDate endOfTwelveMonthsAgo = startOfCurrentMonth.minusDays(1);
            startDate = startOfTwelveMonthsAgo;
            endDate = endOfTwelveMonthsAgo;
        } else if (!timeLineType.equals(TimeLineType.FROM_START_DATE)) {
            throw new InvalidException(ERROR_INVALID_TIMELINE_TYPE);
        }
        return getPortfolioWiseAmountStatistics(startDate, endDate, timeLineType, forRefreshCache, portfolioName);
    }

    private static List<PortfolioWiseAmountStatisticsResponse> getPortfolioWiseAmountStatistics(LocalDate startDate, LocalDate endDate, TimeLineType timeLineType, Boolean forRefreshCache, String portfolioName) {

        List<PortfolioWiseAmountStatisticsResponse> portfolioWiseAmountStatisticsResponseList = new ArrayList<>();
        List<PortLoanDetails> portLoanDetailsList;

        if (Boolean.TRUE.equals(forRefreshCache))
            portLoanDetailsList = portLoanDetailsRepository.findAllByPortfolioNameAndIsActive(portfolioName,Boolean.TRUE);
        else
            portLoanDetailsList = portLoanDetailsRepository.findAllByIsActive(Boolean.TRUE);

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
                setAmountStatisticsByTimeLineType(portLoanDetails.getId(), timeLineType.equals(TimeLineType.FROM_START_DATE) ? null : CommonUtils.getDate(startDate), timeLineType.equals(TimeLineType.FROM_START_DATE) ? null : CommonUtils.getDate(endDate), portLoanDetails, amountStatisticsResponse);

            portfolioWiseAmountStatisticsResponseList.add(new PortfolioWiseAmountStatisticsResponse(entry.getKey(), amountStatisticsResponse.getTotalAmountCollected(), amountStatisticsResponse.getTotalAmountOutStandingOnDate(), amountStatisticsResponse.getTotalPrincipalOutStandingAmount()));
        }
        return portfolioWiseAmountStatisticsResponseList;
    }

    private static void setAmountStatisticsByTimeLineType(Long portLoanDetailsId, Date startDate, Date endDate, PortLoanDetails portLoanDetails, AmountStatisticsResponse amountStatisticsResponse) {

        List<PaymentHistory> paymentHistoryList = paymentHistoryRepository.findAllByPortLoanDetailsIdAndDateRange(portLoanDetailsId, startDate, endDate);

        if (!paymentHistoryList.isEmpty()) {
            PaymentHistory paymentHistory = paymentHistoryList.get(0);
            amountStatisticsResponse.setTotalAmountOutStandingOnDate(amountStatisticsResponse.getTotalAmountOutStandingOnDate().add(paymentHistory.getAmountOutstandingBeforePayment()));
            amountStatisticsResponse.setTotalPrincipalOutStandingAmount(amountStatisticsResponse.getTotalPrincipalOutStandingAmount().add(paymentHistory.getPrincipalOutstandingBeforePayment()));
            amountStatisticsResponse.setTotalAmountCollected(amountStatisticsResponse.getTotalAmountCollected().add(paymentHistoryList.stream().map(PaymentHistory::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add)));
        } else {
            amountStatisticsResponse.setTotalAmountOutStandingOnDate(amountStatisticsResponse.getTotalAmountOutStandingOnDate().add(portLoanDetails.getAmountOutstandingOnDate()));
            amountStatisticsResponse.setTotalPrincipalOutStandingAmount(amountStatisticsResponse.getTotalPrincipalOutStandingAmount().add(portLoanDetails.getPrincipalOutstanding()));
            amountStatisticsResponse.setTotalAmountCollected(amountStatisticsResponse.getTotalAmountCollected().add(BigDecimal.ZERO));
        }
    }

    private static void setPortfolioTimeLineMap(){

        for (Map.Entry<String, Map<TimeLineType, AmountStatisticsResponse>> portfolioEntry : portfolioMap.entrySet()) {
            String portfolioName = portfolioEntry.getKey();
            Map<TimeLineType, AmountStatisticsResponse> timelineMap = portfolioEntry.getValue();

            for (Map.Entry<TimeLineType, AmountStatisticsResponse> timelineEntry : timelineMap.entrySet()) {
                TimeLineType timelineType = timelineEntry.getKey();
                AmountStatisticsResponse statisticsResponse = timelineEntry.getValue();

                portfolioTimeLineMap.computeIfAbsent(timelineType, k -> new LinkedHashMap<>()).put(portfolioName, statisticsResponse);
            }
        }
    }

    public static Map<String, AmountStatisticsResponse> getPortfolioAmountStats(TimeLineType timeLineType) {
        return portfolioTimeLineMap.containsKey(timeLineType) ? portfolioTimeLineMap.get(timeLineType) : new LinkedHashMap<>();
    }

    private static void updatePortfolioTimeLineMap(String portfolioName){

        Map<TimeLineType, AmountStatisticsResponse> timeLineTypeAmountStatisticsResponseMap = portfolioMap.get(portfolioName);

        for (TimeLineType timeLineType : TimeLineType.values()){
            AmountStatisticsResponse amountStatisticsResponse = timeLineTypeAmountStatisticsResponseMap.get(timeLineType);
            Map<String, AmountStatisticsResponse> amountStatisticsResponseMap = portfolioTimeLineMap.get(timeLineType);
            amountStatisticsResponseMap.put(portfolioName,amountStatisticsResponse);
        }
    }

}
