package com.taxreturn.service;

import com.taxreturn.entity.Notification;
import com.taxreturn.entity.User;
import com.taxreturn.entity.TaxReturn;
import com.taxreturn.repository.NotificationRepository;
import com.taxreturn.repository.UserRepository;
import com.taxreturn.repository.TaxReturnRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final TaxReturnRepository taxReturnRepository;
    private final EmailService emailService;
    
    /**
     * 通知を作成
     */
    public Notification createNotification(User user, String title, String message, Notification.NotificationType type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        
        return notificationRepository.save(notification);
    }
    
    /**
     * 確定申告期限の通知
     */
    @Scheduled(cron = "0 0 9 * * *") // 毎日午前9時に実行
    public void sendTaxFilingDeadlineNotifications() {
        LocalDate today = LocalDate.now();
        LocalDate deadline = LocalDate.of(today.getYear(), 3, 15);
        
        // 期限が30日以内の場合
        if (today.plusDays(30).isAfter(deadline) && today.isBefore(deadline)) {
            List<User> users = userRepository.findByIsActive(true);
            
            for (User user : users) {
                // 今年の確定申告書が未提出かチェック
                List<TaxReturn> currentYearReturns = taxReturnRepository.findByUserIdAndTaxYear(
                        user.getId(), today.getYear());
                
                boolean hasSubmitted = currentYearReturns.stream()
                        .anyMatch(tr -> tr.getStatus() == TaxReturn.TaxReturnStatus.SUBMITTED ||
                                      tr.getStatus() == TaxReturn.TaxReturnStatus.APPROVED);
                
                if (!hasSubmitted) {
                    long daysUntilDeadline = java.time.temporal.ChronoUnit.DAYS.between(today, deadline);
                    
                    String title = "確定申告期限のお知らせ";
                    String message = String.format(
                            "確定申告の提出期限（%s年3月15日）まであと%d日です。\n" +
                            "まだ確定申告書を提出されていない場合は、お早めにご提出ください。",
                            today.getYear(), daysUntilDeadline);
                    
                    createNotification(user, title, message, Notification.NotificationType.WARNING);
                    
                    // メール通知も送信
                    emailService.sendTaxFilingReminder(user, daysUntilDeadline);
                }
            }
        }
    }
    
    /**
     * 控除証明書の期限通知
     */
    @Scheduled(cron = "0 0 10 1 1 *") // 1月1日午前10時に実行
    public void sendDeductionDocumentReminders() {
        List<User> users = userRepository.findByIsActive(true);
        
        for (User user : users) {
            String title = "控除証明書の準備について";
            String message = "確定申告に必要な控除証明書の準備を開始してください。\n" +
                    "以下の証明書が必要になる場合があります：\n" +
                    "• 医療費控除証明書\n" +
                    "• 生命保険料控除証明書\n" +
                    "• 地震保険料控除証明書\n" +
                    "• 社会保険料控除証明書";
            
            createNotification(user, title, message, Notification.NotificationType.INFO);
        }
    }
    
    /**
     * 還付金の通知
     */
    public void sendRefundNotification(User user, TaxReturn taxReturn, BigDecimal refundAmount) {
        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            String title = "還付金のお知らせ";
            String message = String.format(
                    "%d年分の確定申告で還付金が発生しました。\n" +
                    "還付金額：¥%,s\n" +
                    "還付金は通常、申告後1〜2ヶ月で振り込まれます。",
                    taxReturn.getTaxYear(), refundAmount.toPlainString());
            
            createNotification(user, title, message, Notification.NotificationType.SUCCESS);
            
            // メール通知も送信
            emailService.sendRefundNotification(user, taxReturn, refundAmount);
        }
    }
    
    /**
     * 申告書の承認通知
     */
    public void sendApprovalNotification(User user, TaxReturn taxReturn) {
        String title = "確定申告書の承認完了";
        String message = String.format(
                "%d年分の確定申告書が承認されました。\n" +
                "申告書番号：%d\n" +
                "承認日時：%s",
                taxReturn.getTaxYear(),
                taxReturn.getId(),
                taxReturn.getApprovedAt().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm")));
        
        createNotification(user, title, message, Notification.NotificationType.SUCCESS);
        
        // メール通知も送信
        emailService.sendApprovalNotification(user, taxReturn);
    }
    
    /**
     * 申告書の却下通知
     */
    public void sendRejectionNotification(User user, TaxReturn taxReturn, String reason) {
        String title = "確定申告書の却下について";
        String message = String.format(
                "%d年分の確定申告書が却下されました。\n" +
                "却下理由：%s\n" +
                "修正後、再度提出してください。",
                taxReturn.getTaxYear(), reason);
        
        createNotification(user, title, message, Notification.NotificationType.ERROR);
        
        // メール通知も送信
        emailService.sendRejectionNotification(user, taxReturn, reason);
    }
    
    /**
     * システムメンテナンス通知
     */
    public void sendMaintenanceNotification(String maintenanceDate, String duration) {
        List<User> users = userRepository.findByIsActive(true);
        
        String title = "システムメンテナンスのお知らせ";
        String message = String.format(
                "システムメンテナンスを実施いたします。\n" +
                "日時：%s\n" +
                "予定時間：%s\n" +
                "メンテナンス中はサービスをご利用いただけません。",
                maintenanceDate, duration);
        
        for (User user : users) {
            createNotification(user, title, message, Notification.NotificationType.INFO);
        }
    }
    
    /**
     * 新機能のお知らせ
     */
    public void sendFeatureUpdateNotification(String featureName, String description) {
        List<User> users = userRepository.findByIsActive(true);
        
        String title = "新機能のお知らせ";
        String message = String.format(
                "新機能「%s」が追加されました。\n%s",
                featureName, description);
        
        for (User user : users) {
            createNotification(user, title, message, Notification.NotificationType.INFO);
        }
    }
    
    /**
     * 未読通知を取得
     */
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(userId, false);
    }
    
    /**
     * 通知を既読にする
     */
    public void markAsRead(Long notificationId) {
        Optional<Notification> notification = notificationRepository.findById(notificationId);
        if (notification.isPresent()) {
            Notification notif = notification.get();
            notif.setIsRead(true);
            notificationRepository.save(notif);
        }
    }
    
    /**
     * 通知を削除
     */
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }
    
    /**
     * 古い通知を自動削除（90日以上前の既読通知）
     */
    @Scheduled(cron = "0 0 2 * * *") // 毎日午前2時に実行
    public void cleanupOldNotifications() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(90);
        List<Notification> oldNotifications = notificationRepository.findByIsReadAndCreatedAtBefore(true, cutoffDate);
        
        for (Notification notification : oldNotifications) {
            notificationRepository.delete(notification);
        }
        
        log.info("Cleaned up {} old notifications", oldNotifications.size());
    }
    
    /**
     * 通知統計を取得
     */
    public Map<String, Object> getNotificationStats(Long userId) {
        Map<String, Object> stats = new java.util.HashMap<>();
        
        long totalNotifications = notificationRepository.countByUserId(userId);
        long unreadNotifications = notificationRepository.countByUserIdAndIsRead(userId, false);
        long readNotifications = notificationRepository.countByUserIdAndIsRead(userId, true);
        
        stats.put("total", totalNotifications);
        stats.put("unread", unreadNotifications);
        stats.put("read", readNotifications);
        
        return stats;
    }
} 