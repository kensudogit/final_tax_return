package com.taxreturn.service;

import com.taxreturn.entity.TaxReturn;
import com.taxreturn.entity.Income;
import com.taxreturn.entity.Deduction;
import com.taxreturn.entity.Dependent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvancedTaxCalculationService {
    
    private final TaxCalculationService basicTaxCalculationService;
    
    /**
     * 総合課税の計算
     */
    public Map<String, Object> calculateComprehensiveTax(TaxReturn taxReturn) {
        Map<String, Object> result = new HashMap<>();
        
        // 各種所得の分類
        Map<String, BigDecimal> incomeByType = classifyIncomeByType(taxReturn.getIncomes());
        
        // 所得控除の計算
        BigDecimal totalDeductions = calculateAdvancedDeductions(taxReturn);
        
        // 課税所得の計算
        BigDecimal totalIncome = incomeByType.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxableIncome = totalIncome.subtract(totalDeductions);
        
        // 税額の計算
        BigDecimal incomeTax = basicTaxCalculationService.calculateIncomeTax(taxableIncome);
        
        // 復興特別所得税の計算
        BigDecimal reconstructionTax = calculateReconstructionTax(incomeTax);
        
        // 住民税の計算
        BigDecimal residenceTax = calculateResidenceTax(taxableIncome);
        
        result.put("totalIncome", totalIncome);
        result.put("totalDeductions", totalDeductions);
        result.put("taxableIncome", taxableIncome);
        result.put("incomeTax", incomeTax);
        result.put("reconstructionTax", reconstructionTax);
        result.put("residenceTax", residenceTax);
        result.put("totalTax", incomeTax.add(reconstructionTax).add(residenceTax));
        result.put("incomeByType", incomeByType);
        
        return result;
    }
    
    /**
     * 所得を種類別に分類
     */
    private Map<String, BigDecimal> classifyIncomeByType(List<Income> incomes) {
        Map<String, BigDecimal> incomeByType = new HashMap<>();
        
        for (Income income : incomes) {
            String type = income.getIncomeType().getDisplayName();
            incomeByType.merge(type, income.getAmount(), BigDecimal::add);
        }
        
        return incomeByType;
    }
    
    /**
     * 高度な控除計算
     */
    private BigDecimal calculateAdvancedDeductions(TaxReturn taxReturn) {
        BigDecimal totalDeductions = BigDecimal.ZERO;
        
        // 基礎控除
        totalDeductions = totalDeductions.add(basicTaxCalculationService.calculateBasicDeduction());
        
        // 配偶者控除
        boolean hasSpouse = taxReturn.getDependents().stream()
                .anyMatch(d -> d.getRelationship() == Dependent.Relationship.SPOUSE);
        if (hasSpouse) {
            totalDeductions = totalDeductions.add(basicTaxCalculationService.calculateSpouseDeduction(true, BigDecimal.ZERO));
        }
        
        // 扶養控除
        long dependentCount = taxReturn.getDependents().stream()
                .filter(d -> d.getRelationship() != Dependent.Relationship.SPOUSE)
                .count();
        totalDeductions = totalDeductions.add(basicTaxCalculationService.calculateDependentDeduction((int) dependentCount));
        
        // その他の控除
        for (Deduction deduction : taxReturn.getDeductions()) {
            totalDeductions = totalDeductions.add(deduction.getAmount());
        }
        
        return totalDeductions;
    }
    
    /**
     * 復興特別所得税の計算
     */
    private BigDecimal calculateReconstructionTax(BigDecimal incomeTax) {
        // 復興特別所得税率: 2.1%
        return incomeTax.multiply(new BigDecimal("0.021")).setScale(0, RoundingMode.DOWN);
    }
    
    /**
     * 住民税の計算
     */
    private BigDecimal calculateResidenceTax(BigDecimal taxableIncome) {
        // 都道府県民税: 4%
        // 市町村民税: 6%
        BigDecimal totalRate = new BigDecimal("0.10");
        return taxableIncome.multiply(totalRate).setScale(0, RoundingMode.DOWN);
    }
    
    /**
     * 還付額の計算
     */
    public BigDecimal calculateRefundAmount(TaxReturn taxReturn, BigDecimal withheldTax) {
        Map<String, Object> taxCalculation = calculateComprehensiveTax(taxReturn);
        BigDecimal totalTax = (BigDecimal) taxCalculation.get("totalTax");
        
        BigDecimal refund = withheldTax.subtract(totalTax);
        return refund.compareTo(BigDecimal.ZERO) > 0 ? refund : BigDecimal.ZERO;
    }
    
    /**
     * 税額シミュレーション
     */
    public Map<String, Object> simulateTaxCalculation(BigDecimal income, int dependents, 
                                                     BigDecimal medicalExpenses, BigDecimal socialInsurance) {
        Map<String, Object> simulation = new HashMap<>();
        
        // 控除計算
        BigDecimal basicDeduction = basicTaxCalculationService.calculateBasicDeduction();
        BigDecimal dependentDeduction = basicTaxCalculationService.calculateDependentDeduction(dependents);
        BigDecimal medicalDeduction = basicTaxCalculationService.calculateMedicalExpenseDeduction(medicalExpenses, income);
        BigDecimal socialInsuranceDeduction = basicTaxCalculationService.calculateSocialInsuranceDeduction(socialInsurance);
        
        BigDecimal totalDeductions = basicDeduction.add(dependentDeduction)
                .add(medicalDeduction).add(socialInsuranceDeduction);
        
        // 課税所得
        BigDecimal taxableIncome = income.subtract(totalDeductions);
        if (taxableIncome.compareTo(BigDecimal.ZERO) < 0) {
            taxableIncome = BigDecimal.ZERO;
        }
        
        // 税額計算
        BigDecimal incomeTax = basicTaxCalculationService.calculateIncomeTax(taxableIncome);
        BigDecimal reconstructionTax = calculateReconstructionTax(incomeTax);
        BigDecimal residenceTax = calculateResidenceTax(taxableIncome);
        BigDecimal totalTax = incomeTax.add(reconstructionTax).add(residenceTax);
        
        simulation.put("income", income);
        simulation.put("totalDeductions", totalDeductions);
        simulation.put("taxableIncome", taxableIncome);
        simulation.put("incomeTax", incomeTax);
        simulation.put("reconstructionTax", reconstructionTax);
        simulation.put("residenceTax", residenceTax);
        simulation.put("totalTax", totalTax);
        simulation.put("effectiveTaxRate", totalTax.divide(income, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
        
        return simulation;
    }
    
    /**
     * 最適化提案
     */
    public Map<String, Object> getOptimizationSuggestions(TaxReturn taxReturn) {
        Map<String, Object> suggestions = new HashMap<>();
        
        // 控除の最適化提案
        List<String> deductionSuggestions = getDeductionSuggestions(taxReturn);
        suggestions.put("deductionSuggestions", deductionSuggestions);
        
        // 節税の可能性
        BigDecimal potentialSavings = calculatePotentialSavings(taxReturn);
        suggestions.put("potentialSavings", potentialSavings);
        
        // 推奨アクション
        List<String> recommendedActions = getRecommendedActions(taxReturn);
        suggestions.put("recommendedActions", recommendedActions);
        
        return suggestions;
    }
    
    private List<String> getDeductionSuggestions(TaxReturn taxReturn) {
        List<String> suggestions = new java.util.ArrayList<>();
        
        // 医療費控除の提案
        if (taxReturn.getDeductions().stream()
                .noneMatch(d -> d.getDeductionType() == Deduction.DeductionType.MEDICAL_EXPENSE)) {
            suggestions.add("医療費控除の適用を検討してください（年間10万円を超える医療費がある場合）");
        }
        
        // 生命保険料控除の提案
        if (taxReturn.getDeductions().stream()
                .noneMatch(d -> d.getDeductionType() == Deduction.DeductionType.LIFE_INSURANCE)) {
            suggestions.add("生命保険料控除の適用を検討してください（年間12,000円まで控除可能）");
        }
        
        // 地震保険料控除の提案
        if (taxReturn.getDeductions().stream()
                .noneMatch(d -> d.getDeductionType() == Deduction.DeductionType.EARTHQUAKE_INSURANCE)) {
            suggestions.add("地震保険料控除の適用を検討してください（年間50,000円まで控除可能）");
        }
        
        return suggestions;
    }
    
    private BigDecimal calculatePotentialSavings(TaxReturn taxReturn) {
        // 簡易的な節税可能性の計算
        BigDecimal currentTax = basicTaxCalculationService.calculateIncomeTax(taxReturn.getTaxableIncome());
        BigDecimal potentialDeductions = new BigDecimal("100000"); // 仮の追加控除額
        BigDecimal newTaxableIncome = taxReturn.getTaxableIncome().subtract(potentialDeductions);
        if (newTaxableIncome.compareTo(BigDecimal.ZERO) < 0) {
            newTaxableIncome = BigDecimal.ZERO;
        }
        BigDecimal newTax = basicTaxCalculationService.calculateIncomeTax(newTaxableIncome);
        
        return currentTax.subtract(newTax);
    }
    
    private List<String> getRecommendedActions(TaxReturn taxReturn) {
        List<String> actions = new java.util.ArrayList<>();
        
        actions.add("確定申告書の提出期限（3月15日）までに提出してください");
        actions.add("必要書類を事前に準備してください");
        actions.add("控除証明書の確認を行ってください");
        
        return actions;
    }
} 