package com.taxreturn.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.layout.borders.SolidBorder;
import com.taxreturn.entity.TaxReturn;
import com.taxreturn.entity.Income;
import com.taxreturn.entity.Deduction;
import com.taxreturn.entity.Dependent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PdfGenerationService {
    
    private final AdvancedTaxCalculationService advancedTaxCalculationService;
    
    /**
     * 確定申告書のPDFを生成
     */
    public byte[] generateTaxReturnPdf(TaxReturn taxReturn) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        
        // フォントの設定（デフォルトフォントを使用）
        PdfFont font = PdfFontFactory.createFont();
        
        // ヘッダー
        addHeader(document, font, taxReturn);
        
        // 納税者情報
        addTaxpayerInfo(document, font, taxReturn);
        
        // 収入の内訳
        addIncomeDetails(document, font, taxReturn);
        
        // 控除の内訳
        addDeductionDetails(document, font, taxReturn);
        
        // 扶養家族
        addDependentDetails(document, font, taxReturn);
        
        // 税額計算
        addTaxCalculation(document, font, taxReturn);
        
        // 最適化提案
        addOptimizationSuggestions(document, font, taxReturn);
        
        document.close();
        return baos.toByteArray();
    }
    
    private void addHeader(Document document, PdfFont font, TaxReturn taxReturn) {
        Paragraph title = new Paragraph("確定申告書")
                .setFont(font)
                .setFontSize(20)
                .setTextAlignment(TextAlignment.CENTER)
                .setBold();
        
        Paragraph subtitle = new Paragraph(taxReturn.getTaxYear() + "年分")
                .setFont(font)
                .setFontSize(16)
                .setTextAlignment(TextAlignment.CENTER);
        
        document.add(title);
        document.add(subtitle);
        document.add(new Paragraph(""));
    }
    
    private void addTaxpayerInfo(Document document, PdfFont font, TaxReturn taxReturn) {
        Table table = new Table(2).useAllAvailableWidth();
        
        table.addCell(createCell("納税者氏名", font, true));
        table.addCell(createCell(taxReturn.getUser().getFullName(), font, false));
        
        table.addCell(createCell("住所", font, true));
        table.addCell(createCell(taxReturn.getUser().getAddress(), font, false));
        
        table.addCell(createCell("生年月日", font, true));
        table.addCell(createCell(taxReturn.getUser().getBirthDate().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")), font, false));
        
        table.addCell(createCell("申告区分", font, true));
        table.addCell(createCell(getFilingStatusText(taxReturn.getFilingStatus()), font, false));
        
        document.add(new Paragraph("納税者情報").setFont(font).setFontSize(14).setBold());
        document.add(table);
        document.add(new Paragraph(""));
    }
    
    private void addIncomeDetails(Document document, PdfFont font, TaxReturn taxReturn) {
        document.add(new Paragraph("収入の内訳").setFont(font).setFontSize(14).setBold());
        
        Table table = new Table(4).useAllAvailableWidth();
        table.addHeaderCell(createCell("所得の種類", font, true));
        table.addHeaderCell(createCell("金額", font, true));
        table.addHeaderCell(createCell("源泉", font, true));
        table.addHeaderCell(createCell("備考", font, true));
        
        for (Income income : taxReturn.getIncomes()) {
            table.addCell(createCell(income.getIncomeType().getDisplayName(), font, false));
            table.addCell(createCell(formatCurrency(income.getAmount()), font, false));
            table.addCell(createCell(income.getSource() != null ? income.getSource() : "", font, false));
            table.addCell(createCell(income.getDescription() != null ? income.getDescription() : "", font, false));
        }
        
        document.add(table);
        document.add(new Paragraph(""));
    }
    
    private void addDeductionDetails(Document document, PdfFont font, TaxReturn taxReturn) {
        document.add(new Paragraph("控除の内訳").setFont(font).setFontSize(14).setBold());
        
        Table table = new Table(3).useAllAvailableWidth();
        table.addHeaderCell(createCell("控除の種類", font, true));
        table.addHeaderCell(createCell("金額", font, true));
        table.addHeaderCell(createCell("備考", font, true));
        
        for (Deduction deduction : taxReturn.getDeductions()) {
            table.addCell(createCell(deduction.getDeductionType().getDisplayName(), font, false));
            table.addCell(createCell(formatCurrency(deduction.getAmount()), font, false));
            table.addCell(createCell(deduction.getDescription() != null ? deduction.getDescription() : "", font, false));
        }
        
        document.add(table);
        document.add(new Paragraph(""));
    }
    
    private void addDependentDetails(Document document, PdfFont font, TaxReturn taxReturn) {
        if (!taxReturn.getDependents().isEmpty()) {
            document.add(new Paragraph("扶養家族").setFont(font).setFontSize(14).setBold());
            
            Table table = new Table(4).useAllAvailableWidth();
            table.addHeaderCell(createCell("続柄", font, true));
            table.addHeaderCell(createCell("氏名", font, true));
            table.addHeaderCell(createCell("生年月日", font, true));
            table.addHeaderCell(createCell("備考", font, true));
            
            for (Dependent dependent : taxReturn.getDependents()) {
                table.addCell(createCell(dependent.getRelationship().getDisplayName(), font, false));
                table.addCell(createCell(dependent.getFullName(), font, false));
                table.addCell(createCell(dependent.getBirthDate().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")), font, false));
                
                String note = "";
                if (dependent.getIsStudent()) note += "学生 ";
                if (dependent.getIsDisabled()) note += "障害者";
                table.addCell(createCell(note, font, false));
            }
            
            document.add(table);
            document.add(new Paragraph(""));
        }
    }
    
    private void addTaxCalculation(Document document, PdfFont font, TaxReturn taxReturn) {
        document.add(new Paragraph("税額計算").setFont(font).setFontSize(14).setBold());
        
        Map<String, Object> calculation = advancedTaxCalculationService.calculateComprehensiveTax(taxReturn);
        
        Table table = new Table(2).useAllAvailableWidth();
        
        table.addCell(createCell("収入合計", font, true));
        table.addCell(createCell(formatCurrency((BigDecimal) calculation.get("totalIncome")), font, false));
        
        table.addCell(createCell("控除合計", font, true));
        table.addCell(createCell(formatCurrency((BigDecimal) calculation.get("totalDeductions")), font, false));
        
        table.addCell(createCell("課税所得", font, true));
        table.addCell(createCell(formatCurrency((BigDecimal) calculation.get("taxableIncome")), font, false));
        
        table.addCell(createCell("所得税", font, true));
        table.addCell(createCell(formatCurrency((BigDecimal) calculation.get("incomeTax")), font, false));
        
        table.addCell(createCell("復興特別所得税", font, true));
        table.addCell(createCell(formatCurrency((BigDecimal) calculation.get("reconstructionTax")), font, false));
        
        table.addCell(createCell("住民税", font, true));
        table.addCell(createCell(formatCurrency((BigDecimal) calculation.get("residenceTax")), font, false));
        
        table.addCell(createCell("税額合計", font, true));
        table.addCell(createCell(formatCurrency((BigDecimal) calculation.get("totalTax")), font, false));
        
        document.add(table);
        document.add(new Paragraph(""));
    }
    
    private void addOptimizationSuggestions(Document document, PdfFont font, TaxReturn taxReturn) {
        document.add(new Paragraph("最適化提案").setFont(font).setFontSize(14).setBold());
        
        Map<String, Object> suggestions = advancedTaxCalculationService.getOptimizationSuggestions(taxReturn);
        
        @SuppressWarnings("unchecked")
        List<String> deductionSuggestions = (List<String>) suggestions.get("deductionSuggestions");
        BigDecimal potentialSavings = (BigDecimal) suggestions.get("potentialSavings");
        @SuppressWarnings("unchecked")
        List<String> recommendedActions = (List<String>) suggestions.get("recommendedActions");
        
        if (!deductionSuggestions.isEmpty()) {
            document.add(new Paragraph("控除の最適化提案:").setFont(font).setFontSize(12).setBold());
            for (String suggestion : deductionSuggestions) {
                document.add(new Paragraph("• " + suggestion).setFont(font).setFontSize(10));
            }
            document.add(new Paragraph(""));
        }
        
        if (potentialSavings.compareTo(BigDecimal.ZERO) > 0) {
            document.add(new Paragraph("推定節税額: " + formatCurrency(potentialSavings))
                    .setFont(font).setFontSize(12).setBold());
            document.add(new Paragraph(""));
        }
        
        document.add(new Paragraph("推奨アクション:").setFont(font).setFontSize(12).setBold());
        for (String action : recommendedActions) {
            document.add(new Paragraph("• " + action).setFont(font).setFontSize(10));
        }
    }
    
    private Cell createCell(String text, PdfFont font, boolean isHeader) {
        Cell cell = new Cell().add(new Paragraph(text).setFont(font));
        if (isHeader) {
            cell.setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY);
            cell.setBold();
        }
        return cell;
    }
    
    private String formatCurrency(BigDecimal amount) {
        return "¥" + amount.toPlainString();
    }
    
    private String getFilingStatusText(TaxReturn.FilingStatus status) {
        switch (status) {
            case SINGLE: return "単身";
            case MARRIED: return "配偶者有り";
            case HEAD_OF_HOUSEHOLD: return "世帯主";
            default: return "";
        }
    }
    
    /**
     * 簡易版確定申告書のPDFを生成
     */
    public byte[] generateSimpleTaxReturnPdf(TaxReturn taxReturn) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        
        PdfFont font = PdfFontFactory.createFont(PdfEncodings.UTF8);
        
        // 簡易版の内容
        document.add(new Paragraph("簡易確定申告書").setFont(font).setFontSize(18).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph(taxReturn.getTaxYear() + "年分").setFont(font).setFontSize(14).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph(""));
        
        // 基本情報のみ
        Table table = new Table(2).useAllAvailableWidth();
        table.addCell(createCell("納税者氏名", font, true));
        table.addCell(createCell(taxReturn.getUser().getFullName(), font, false));
        table.addCell(createCell("収入合計", font, true));
        table.addCell(createCell(formatCurrency(taxReturn.getTotalIncome()), font, false));
        table.addCell(createCell("控除合計", font, true));
        table.addCell(createCell(formatCurrency(taxReturn.getTotalDeductions()), font, false));
        table.addCell(createCell("税額", font, true));
        table.addCell(createCell(formatCurrency(taxReturn.getTaxAmount()), font, false));
        
        document.add(table);
        document.close();
        return baos.toByteArray();
    }
} 