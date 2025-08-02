package com.taxreturn.service;

import com.taxreturn.entity.TaxReturn;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaxCalculationService {
    
    // 2024年度の所得税税率表
    private static final List<TaxBracket> TAX_BRACKETS = List.of(
        new TaxBracket(new BigDecimal("1950000"), new BigDecimal("0.05"), BigDecimal.ZERO),
        new TaxBracket(new BigDecimal("3300000"), new BigDecimal("0.10"), new BigDecimal("97500")),
        new TaxBracket(new BigDecimal("6950000"), new BigDecimal("0.20"), new BigDecimal("427500")),
        new TaxBracket(new BigDecimal("9000000"), new BigDecimal("0.23"), new BigDecimal("636000")),
        new TaxBracket(new BigDecimal("18000000"), new BigDecimal("0.33"), new BigDecimal("1536000")),
        new TaxBracket(new BigDecimal("40000000"), new BigDecimal("0.40"), new BigDecimal("2796000")),
        new TaxBracket(new BigDecimal("999999999"), new BigDecimal("0.45"), new BigDecimal("4796000"))
    );
    
    // 控除額
    private static final BigDecimal BASIC_DEDUCTION = new BigDecimal("480000");
    private static final BigDecimal SPOUSE_DEDUCTION = new BigDecimal("380000");
    private static final BigDecimal DEPENDENT_DEDUCTION = new BigDecimal("380000");
    private static final BigDecimal DISABILITY_DEDUCTION = new BigDecimal("270000");
    private static final BigDecimal WIDOW_DEDUCTION = new BigDecimal("270000");
    private static final BigDecimal WORKING_STUDENT_DEDUCTION = new BigDecimal("270000");
    
    /**
     * 確定申告書の税額を計算する
     */
    public void calculateTax(TaxReturn taxReturn) {
        // 収入合計を計算
        taxReturn.calculateTotalIncome();
        
        // 控除合計を計算
        taxReturn.calculateTotalDeductions();
        
        // 課税所得を計算
        taxReturn.calculateTaxableIncome();
        
        // 所得税を計算
        BigDecimal incomeTax = calculateIncomeTax(taxReturn.getTaxableIncome());
        taxReturn.setTaxAmount(incomeTax);
        
        // 還付額を計算（仮払い税額がある場合）
        // ここでは簡略化のため0としている
        taxReturn.setRefundAmount(BigDecimal.ZERO);
        
        log.info("Tax calculation completed for tax return ID: {}", taxReturn.getId());
    }
    
    /**
     * 所得税を計算する
     */
    public BigDecimal calculateIncomeTax(BigDecimal taxableIncome) {
        if (taxableIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        for (TaxBracket bracket : TAX_BRACKETS) {
            if (taxableIncome.compareTo(bracket.getBracket()) <= 0) {
                BigDecimal excessIncome = taxableIncome.subtract(bracket.getBracket().subtract(new BigDecimal("1950000")));
                if (excessIncome.compareTo(BigDecimal.ZERO) < 0) {
                    excessIncome = BigDecimal.ZERO;
                }
                return bracket.getBaseTax().add(excessIncome.multiply(bracket.getRate()));
            }
        }
        
        // 最高税率の場合
        TaxBracket highestBracket = TAX_BRACKETS.get(TAX_BRACKETS.size() - 1);
        BigDecimal excessIncome = taxableIncome.subtract(highestBracket.getBracket());
        return highestBracket.getBaseTax().add(excessIncome.multiply(highestBracket.getRate()));
    }
    
    /**
     * 基礎控除を計算する
     */
    public BigDecimal calculateBasicDeduction() {
        return BASIC_DEDUCTION;
    }
    
    /**
     * 配偶者控除を計算する
     */
    public BigDecimal calculateSpouseDeduction(boolean hasSpouse, BigDecimal spouseIncome) {
        if (!hasSpouse || spouseIncome.compareTo(new BigDecimal("480000")) >= 0) {
            return BigDecimal.ZERO;
        }
        return SPOUSE_DEDUCTION;
    }
    
    /**
     * 扶養控除を計算する
     */
    public BigDecimal calculateDependentDeduction(int dependentCount) {
        return DEPENDENT_DEDUCTION.multiply(new BigDecimal(dependentCount));
    }
    
    /**
     * 医療費控除を計算する
     */
    public BigDecimal calculateMedicalExpenseDeduction(BigDecimal medicalExpenses, BigDecimal income) {
        BigDecimal threshold = new BigDecimal("100000");
        BigDecimal deduction = medicalExpenses.subtract(threshold);
        
        if (deduction.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        // 所得金額の5%との比較
        BigDecimal incomeBasedThreshold = income.multiply(new BigDecimal("0.05"));
        if (deduction.compareTo(incomeBasedThreshold) > 0) {
            deduction = incomeBasedThreshold;
        }
        
        return deduction.setScale(0, RoundingMode.DOWN);
    }
    
    /**
     * 社会保険料控除を計算する
     */
    public BigDecimal calculateSocialInsuranceDeduction(BigDecimal socialInsuranceAmount) {
        return socialInsuranceAmount;
    }
    
    /**
     * 生命保険料控除を計算する
     */
    public BigDecimal calculateLifeInsuranceDeduction(BigDecimal lifeInsuranceAmount) {
        BigDecimal maxDeduction = new BigDecimal("12000");
        return lifeInsuranceAmount.compareTo(maxDeduction) > 0 ? maxDeduction : lifeInsuranceAmount;
    }
    
    /**
     * 地震保険料控除を計算する
     */
    public BigDecimal calculateEarthquakeInsuranceDeduction(BigDecimal earthquakeInsuranceAmount) {
        BigDecimal maxDeduction = new BigDecimal("50000");
        return earthquakeInsuranceAmount.compareTo(maxDeduction) > 0 ? maxDeduction : earthquakeInsuranceAmount;
    }
    
    /**
     * 税率区分クラス
     */
    private static class TaxBracket {
        private final BigDecimal bracket;
        private final BigDecimal rate;
        private final BigDecimal baseTax;
        
        public TaxBracket(BigDecimal bracket, BigDecimal rate, BigDecimal baseTax) {
            this.bracket = bracket;
            this.rate = rate;
            this.baseTax = baseTax;
        }
        
        public BigDecimal getBracket() { return bracket; }
        public BigDecimal getRate() { return rate; }
        public BigDecimal getBaseTax() { return baseTax; }
    }
} 