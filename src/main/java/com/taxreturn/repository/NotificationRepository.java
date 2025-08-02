package com.taxreturn.repository;

import com.taxreturn.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<Notification> findByUserIdAndIsReadOrderByCreatedAtDesc(Long userId, Boolean isRead);
    
    List<Notification> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, Notification.NotificationType type);
    
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.isRead = :isRead AND n.createdAt >= :since")
    List<Notification> findByUserIdAndIsReadAndCreatedAtSince(@Param("userId") Long userId, 
                                                             @Param("isRead") Boolean isRead, 
                                                             @Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.isRead = :isRead")
    long countByUserIdAndIsRead(@Param("userId") Long userId, @Param("isRead") Boolean isRead);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
    
    @Query("SELECT n FROM Notification n WHERE n.isRead = :isRead AND n.createdAt < :before")
    List<Notification> findByIsReadAndCreatedAtBefore(@Param("isRead") Boolean isRead, 
                                                     @Param("before") LocalDateTime before);
    
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.type = :type AND n.createdAt >= :since")
    List<Notification> findRecentByUserIdAndType(@Param("userId") Long userId, 
                                                @Param("type") Notification.NotificationType type, 
                                                @Param("since") LocalDateTime since);
} 