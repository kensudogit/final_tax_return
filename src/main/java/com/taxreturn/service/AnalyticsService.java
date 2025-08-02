package com.taxreturn.service;

import com.taxreturn.entity.TaxReturn;
import com.taxreturn.entity.Income;
import com.taxreturn.entity.Deduction;
import com.taxreturn.repository.TaxReturnRepository;
import com.taxreturn.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {
    
    private final TaxReturnRepository taxReturnRepository;
    private final UserRepository userRepository;
    private final AdvancedTaxCalculationService advancedTaxCalculationService;
    
    /**
     * ユーザーの税額推移分析
     */
    public Map<String, Object> getUserTaxTrend(Long userId, int years) {
        Map<String, Object> trend = new HashMap<>();
        
        List<TaxReturn> taxReturns = taxReturnRepository.findByUserId(userId);
        Map<Integer, TaxReturn> taxReturnByYear = taxReturns.stream()
                .collect(Collectors.toMap(TaxReturn::getTaxYear, tr -> tr));
        
        List<Integer> yearsList = new ArrayList<>();
        List<BigDecimal> incomeList = new ArrayList<>();
        List<BigDecimal> taxList = new ArrayList<>();
        List<BigDecimal> effectiveTaxRateList = new ArrayList<>();
        
        int currentYear = Year.now().getValue();
        for (int i = years - 1; i >= 0; i--) {
            int year = currentYear - i;
            yearsList.add(year);
            
            TaxReturn taxReturn = taxReturnByYear.get(year);
            if (taxReturn != null) {
                incomeList.add(taxReturn.getTotalIncome());
                taxList.add(taxReturn.getTaxAmount());
                
                BigDecimal effectiveRate = taxReturn.getTotalIncome().compareTo(BigDecimal.ZERO) > 0 ?
                        taxReturn.getTaxAmount().divide(taxReturn.getTotalIncome(), 4, RoundingMode.HALF_UP)
                                .multiply(new BigDecimal("100")) : BigDecimal.ZERO;
                effectiveTaxRateList.add(effectiveRate);
            } else {
                incomeList.add(BigDecimal.ZERO);
                taxList.add(BigDecimal.ZERO);
                effectiveTaxRateList.add(BigDecimal.ZERO);
            }
        }
        
        trend.put("years", yearsList);
        trend.put("income", incomeList);
        trend.put("tax", taxList);
        trend.put("effectiveTaxRate", effectiveTaxRateList);
        
        return trend;
    }
    
    /**
     * 所得種類別分析
     */
    public Map<String, Object> getIncomeTypeAnalysis(Long userId, Integer taxYear) {
        Map<String, Object> analysis = new HashMap<>();
        
        List<TaxReturn> taxReturns = taxYear != null ?
                taxReturnRepository.findByUserIdAndTaxYear(userId, taxYear) :
                taxReturnRepository.findByUserId(userId);
        
        Map<String, BigDecimal> incomeByType = new HashMap<>();
        Map<String, Integer> countByType = new HashMap<>();
        
        for (TaxReturn taxReturn : taxReturns) {
            for (Income income : taxReturn.getIncomes()) {
                String type = income.getIncomeType().getDisplayName();
                incomeByType.merge(type, income.getAmount(), BigDecimal::add);
                countByType.merge(type, 1, Integer::sum);
            }
        }
        
        analysis.put("incomeByType", incomeByType);
        analysis.put("countByType", countByType);
        
        // 所得の内訳を円グラフ用に変換
        List<Map<String, Object>> pieChartData = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : incomeByType.entrySet()) {
            Map<String, Object> data = new HashMap<>();
            data.put("type", entry.getKey());
            data.put("amount", entry.getValue());
            data.put("count", countByType.get(entry.getKey()));
            pieChartData.add(data);
        }
        analysis.put("pieChartData", pieChartData);
        
        return analysis;
    }
    
    /**
     * 控除分析
     */
    public Map<String, Object> getDeductionAnalysis(Long userId, Integer taxYear) {
        Map<String, Object> analysis = new HashMap<>();
        
        List<TaxReturn> taxReturns = taxYear != null ?
                taxReturnRepository.findByUserIdAndTaxYear(userId, taxYear) :
                taxReturnRepository.findByUserId(userId);
        
        Map<String, BigDecimal> deductionByType = new HashMap<>();
        Map<String, Integer> countByType = new HashMap<>();
        
        for (TaxReturn taxReturn : taxReturns) {
            for (Deduction deduction : taxReturn.getDeductions()) {
                String type = deduction.getDeductionType().getDisplayName();
                deductionByType.merge(type, deduction.getAmount(), BigDecimal::add);
                countByType.merge(type, 1, Integer::sum);
            }
        }
        
        analysis.put("deductionByType", deductionByType);
        analysis.put("countByType", countByType);
        
        // 控除の内訳を棒グラフ用に変換
        List<Map<String, Object>> barChartData = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : deductionByType.entrySet()) {
            Map<String, Object> data = new HashMap<>();
            data.put("type", entry.getKey());
            data.put("amount", entry.getValue());
            data.put("count", countByType.get(entry.getKey()));
            barChartData.add(data);
        }
        analysis.put("barChartData", barChartData);
        
        return analysis;
    }
    
    /**
     * 節税可能性分析
     */
    public Map<String, Object> getTaxOptimizationAnalysis(Long userId, Integer taxYear) {
        Map<String, Object> analysis = new HashMap<>();
        
        List<TaxReturn> taxReturns = taxYear != null ?
                taxReturnRepository.findByUserIdAndTaxYear(userId, taxYear) :
                taxReturnRepository.findByUserId(userId);
        
        List<Map<String, Object>> optimizationSuggestions = new ArrayList<>();
        BigDecimal totalPotentialSavings = BigDecimal.ZERO;
        
        for (TaxReturn taxReturn : taxReturns) {
            Map<String, Object> suggestions = advancedTaxCalculationService.getOptimizationSuggestions(taxReturn);
            
            @SuppressWarnings("unchecked")
            List<String> deductionSuggestions = (List<String>) suggestions.get("deductionSuggestions");
            BigDecimal potentialSavings = (BigDecimal) suggestions.get("potentialSavings");
            
            if (!deductionSuggestions.isEmpty() || potentialSavings.compareTo(BigDecimal.ZERO) > 0) {
                Map<String, Object> yearAnalysis = new HashMap<>();
                yearAnalysis.put("taxYear", taxReturn.getTaxYear());
                yearAnalysis.put("suggestions", deductionSuggestions);
                yearAnalysis.put("potentialSavings", potentialSavings);
                optimizationSuggestions.add(yearAnalysis);
                
                totalPotentialSavings = totalPotentialSavings.add(potentialSavings);
            }
        }
        
        analysis.put("optimizationSuggestions", optimizationSuggestions);
        analysis.put("totalPotentialSavings", totalPotentialSavings);
        
        return analysis;
    }
    
    /**
     * 統計サマリー
     */
    public Map<String, Object> getStatisticsSummary() {
        Map<String, Object> summary = new HashMap<>();
        
        // 全体統計
        long totalUsers = userRepository.count();
        long totalTaxReturns = taxReturnRepository.count();
        
        // 申告状況統計
        long draftCount = taxReturnRepository.countByStatus(TaxReturn.TaxReturnStatus.DRAFT);
        long submittedCount = taxReturnRepository.countByStatus(TaxReturn.TaxReturnStatus.SUBMITTED);
        long approvedCount = taxReturnRepository.countByStatus(TaxReturn.TaxReturnStatus.APPROVED);
        long rejectedCount = taxReturnRepository.countByStatus(TaxReturn.TaxReturnStatus.REJECTED);
        
        // 年別統計
        int currentYear = Year.now().getValue();
        List<TaxReturn> currentYearReturns = taxReturnRepository.findByTaxYear(currentYear);
        
        BigDecimal totalIncome = currentYearReturns.stream()
                .map(TaxReturn::getTotalIncome)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalTax = currentYearReturns.stream()
                .map(TaxReturn::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        summary.put("totalUsers", totalUsers);
        summary.put("totalTaxReturns", totalTaxReturns);
        summary.put("draftCount", draftCount);
        summary.put("submittedCount", submittedCount);
        summary.put("approvedCount", approvedCount);
        summary.put("rejectedCount", rejectedCount);
        summary.put("currentYearTotalIncome", totalIncome);
        summary.put("currentYearTotalTax", totalTax);
        
        return summary;
    }
    
    /**
     * 比較分析（同年代・同所得層との比較）
     */
    public Map<String, Object> getComparativeAnalysis(Long userId, Integer taxYear) {
        Map<String, Object> comparison = new HashMap<>();
        
        // ユーザーの情報を取得
        TaxReturn userTaxReturn = taxReturnRepository.findByUserIdAndTaxYear(userId, taxYear).stream()
                .findFirst().orElse(null);
        
        if (userTaxReturn == null) {
            return comparison;
        }
        
        // 同年代のユーザーを取得（簡易的な実装）
        int userAge = Year.now().getValue() - userTaxReturn.getUser().getBirthDate().getYear();
        int ageRangeStart = (userAge / 10) * 10;
        int ageRangeEnd = ageRangeStart + 9;
        
        // 同所得層のユーザーを取得
        BigDecimal userIncome = userTaxReturn.getTotalIncome();
        BigDecimal incomeRangeStart = userIncome.divide(new BigDecimal("1000000"), 0, RoundingMode.DOWN)
                .multiply(new BigDecimal("1000000"));
        BigDecimal incomeRangeEnd = incomeRangeStart.add(new BigDecimal("1000000"));
        
        // 比較対象の税申告書を取得
        List<TaxReturn> comparableReturns = taxReturnRepository.findByIncomeRange(
                incomeRangeStart.doubleValue(), incomeRangeEnd.doubleValue());
        
        // 統計計算
        if (!comparableReturns.isEmpty()) {
            BigDecimal avgIncome = comparableReturns.stream()
                    .map(TaxReturn::getTotalIncome)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(comparableReturns.size()), 2, RoundingMode.HALF_UP);
            
            BigDecimal avgTax = comparableReturns.stream()
                    .map(TaxReturn::getTaxAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(comparableReturns.size()), 2, RoundingMode.HALF_UP);
            
            BigDecimal avgEffectiveRate = avgTax.divide(avgIncome, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            
            comparison.put("userIncome", userIncome);
            comparison.put("userTax", userTaxReturn.getTaxAmount());
            comparison.put("userEffectiveRate", userTaxReturn.getTaxAmount()
                    .divide(userIncome, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
            comparison.put("avgIncome", avgIncome);
            comparison.put("avgTax", avgTax);
            comparison.put("avgEffectiveRate", avgEffectiveRate);
            comparison.put("comparisonCount", comparableReturns.size());
        }
        
        return comparison;
    }
    
    /**
     * 予測分析（来年の税額予測）
     */
    public Map<String, Object> getTaxPrediction(Long userId) {
        Map<String, Object> prediction = new HashMap<>();
        
        // 過去3年のデータを取得
        int currentYear = Year.now().getValue();
        List<TaxReturn> recentReturns = new ArrayList<>();
        
        for (int i = 1; i <= 3; i++) {
            List<TaxReturn> yearReturns = taxReturnRepository.findByUserIdAndTaxYear(userId, currentYear - i);
            if (!yearReturns.isEmpty()) {
                recentReturns.add(yearReturns.get(0));
            }
        }
        
        if (recentReturns.size() >= 2) {
            // 簡易的な線形予測
            BigDecimal avgIncomeGrowth = calculateAverageGrowth(
                    recentReturns.stream().map(TaxReturn::getTotalIncome).collect(Collectors.toList()));
            
            BigDecimal lastIncome = recentReturns.get(0).getTotalIncome();
            BigDecimal predictedIncome = lastIncome.multiply(BigDecimal.ONE.add(avgIncomeGrowth));
            
            // 税額予測
            Map<String, Object> simulation = advancedTaxCalculationService.simulateTaxCalculation(
                    predictedIncome, 0, BigDecimal.ZERO, BigDecimal.ZERO);
            
            prediction.put("predictedIncome", predictedIncome);
            prediction.put("predictedTax", simulation.get("totalTax"));
            prediction.put("predictedEffectiveRate", simulation.get("effectiveTaxRate"));
            prediction.put("confidence", "中"); // 簡易的な信頼度
        }
        
        return prediction;
    }
    
    private BigDecimal calculateAverageGrowth(List<BigDecimal> values) {
        if (values.size() < 2) return BigDecimal.ZERO;
        
        BigDecimal totalGrowth = BigDecimal.ZERO;
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i-1).compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal growth = values.get(i).subtract(values.get(i-1))
                        .divide(values.get(i-1), 4, RoundingMode.HALF_UP);
                totalGrowth = totalGrowth.add(growth);
            }
        }
        
        return totalGrowth.divide(new BigDecimal(values.size() - 1), 4, RoundingMode.HALF_UP);
    }
} 