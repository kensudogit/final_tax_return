package com.taxreturn.service;

import com.taxreturn.entity.User;
import com.taxreturn.entity.TaxReturn;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    /**
     * 確定申告期限リマインダー
     */
    public void sendTaxFilingReminder(User user, long daysUntilDeadline) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("確定申告期限のお知らせ");
            message.setText(String.format(
                    "こんにちは、%s様\n\n" +
                    "確定申告の提出期限まであと%d日です。\n\n" +
                    "まだ確定申告書を提出されていない場合は、お早めにご提出ください。\n\n" +
                    "確定申告システム\n" +
                    "https://taxreturn.com",
                    user.getFullName(), daysUntilDeadline));
            
            mailSender.send(message);
            log.info("Tax filing reminder sent to user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send tax filing reminder to user: {}", user.getEmail(), e);
        }
    }
    
    /**
     * 還付金通知
     */
    public void sendRefundNotification(User user, TaxReturn taxReturn, BigDecimal refundAmount) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("還付金のお知らせ");
            message.setText(String.format(
                    "こんにちは、%s様\n\n" +
                    "%d年分の確定申告で還付金が発生しました。\n\n" +
                    "還付金額：¥%,s\n\n" +
                    "還付金は通常、申告後1〜2ヶ月で振り込まれます。\n\n" +
                    "確定申告システム\n" +
                    "https://taxreturn.com",
                    user.getFullName(), taxReturn.getTaxYear(), refundAmount.toPlainString()));
            
            mailSender.send(message);
            log.info("Refund notification sent to user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send refund notification to user: {}", user.getEmail(), e);
        }
    }
    
    /**
     * 承認通知
     */
    public void sendApprovalNotification(User user, TaxReturn taxReturn) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("確定申告書の承認完了");
            message.setText(String.format(
                    "こんにちは、%s様\n\n" +
                    "%d年分の確定申告書が承認されました。\n\n" +
                    "申告書番号：%d\n" +
                    "承認日時：%s\n\n" +
                    "確定申告システム\n" +
                    "https://taxreturn.com",
                    user.getFullName(),
                    taxReturn.getTaxYear(),
                    taxReturn.getId(),
                    taxReturn.getApprovedAt().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm"))));
            
            mailSender.send(message);
            log.info("Approval notification sent to user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send approval notification to user: {}", user.getEmail(), e);
        }
    }
    
    /**
     * 却下通知
     */
    public void sendRejectionNotification(User user, TaxReturn taxReturn, String reason) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("確定申告書の却下について");
            message.setText(String.format(
                    "こんにちは、%s様\n\n" +
                    "%d年分の確定申告書が却下されました。\n\n" +
                    "却下理由：%s\n\n" +
                    "修正後、再度提出してください。\n\n" +
                    "確定申告システム\n" +
                    "https://taxreturn.com",
                    user.getFullName(), taxReturn.getTaxYear(), reason));
            
            mailSender.send(message);
            log.info("Rejection notification sent to user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send rejection notification to user: {}", user.getEmail(), e);
        }
    }
    
    /**
     * パスワードリセット
     */
    public void sendPasswordResetEmail(User user, String resetToken) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("パスワードリセット");
            message.setText(String.format(
                    "こんにちは、%s様\n\n" +
                    "パスワードリセットのリクエストを受け付けました。\n\n" +
                    "以下のリンクからパスワードを再設定してください：\n" +
                    "https://taxreturn.com/reset-password?token=%s\n\n" +
                    "このリンクは24時間有効です。\n\n" +
                    "確定申告システム\n" +
                    "https://taxreturn.com",
                    user.getFullName(), resetToken));
            
            mailSender.send(message);
            log.info("Password reset email sent to user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send password reset email to user: {}", user.getEmail(), e);
        }
    }
    
    /**
     * アカウント作成確認
     */
    public void sendAccountConfirmation(User user, String confirmationToken) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("アカウント作成確認");
            message.setText(String.format(
                    "こんにちは、%s様\n\n" +
                    "確定申告システムへのご登録ありがとうございます。\n\n" +
                    "以下のリンクからアカウントを有効化してください：\n" +
                    "https://taxreturn.com/confirm-account?token=%s\n\n" +
                    "このリンクは24時間有効です。\n\n" +
                    "確定申告システム\n" +
                    "https://taxreturn.com",
                    user.getFullName(), confirmationToken));
            
            mailSender.send(message);
            log.info("Account confirmation email sent to user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send account confirmation email to user: {}", user.getEmail(), e);
        }
    }
} 