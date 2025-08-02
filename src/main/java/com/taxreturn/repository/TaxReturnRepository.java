package com.taxreturn.repository;

import com.taxreturn.entity.TaxReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 確定申告書リポジトリインターフェース
 * 
 * 確定申告書エンティティのデータアクセスを管理するリポジトリです。
 * Spring Data JPAを使用して基本的なCRUD操作とカスタムクエリを提供します。
 * 
 * 主な機能：
 * - 確定申告書の基本CRUD操作
 * - ユーザー・年度による検索
 * - ステータスによる検索
 * - 収入範囲による検索
 * - 統計情報の取得
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Repository
public interface TaxReturnRepository extends JpaRepository<TaxReturn, Long> {
    
    /**
     * ユーザーIDで確定申告書を検索する
     * 
     * @param userId ユーザーID
     * @return 該当する確定申告書リスト
     */
    List<TaxReturn> findByUserId(Long userId);
    
    /**
     * ユーザーIDと申告年で確定申告書を検索する
     * 
     * @param userId ユーザーID
     * @param taxYear 申告年
     * @return 該当する確定申告書リスト
     */
    List<TaxReturn> findByUserIdAndTaxYear(Long userId, Integer taxYear);
    
    /**
     * ステータスで確定申告書を検索する
     * 
     * @param status 申告書ステータス
     * @return 該当する確定申告書リスト
     */
    List<TaxReturn> findByStatus(TaxReturn.TaxReturnStatus status);
    
    /**
     * 申告年で確定申告書を検索する
     * 
     * @param taxYear 申告年
     * @return 該当する確定申告書リスト
     */
    List<TaxReturn> findByTaxYear(Integer taxYear);
    
    /**
     * ユーザーID、申告年、ステータスで確定申告書を検索する
     * 
     * @param userId ユーザーID
     * @param taxYear 申告年
     * @param status 申告書ステータス
     * @return 該当する確定申告書リスト
     */
    @Query("SELECT tr FROM TaxReturn tr WHERE tr.user.id = :userId AND tr.taxYear = :taxYear AND tr.status = :status")
    List<TaxReturn> findByUserIdAndTaxYearAndStatus(@Param("userId") Long userId, 
                                                   @Param("taxYear") Integer taxYear, 
                                                   @Param("status") TaxReturn.TaxReturnStatus status);
    
    /**
     * ステータスと申告年で確定申告書を検索する
     * 
     * @param status 申告書ステータス
     * @param taxYear 申告年
     * @return 該当する確定申告書リスト
     */
    @Query("SELECT tr FROM TaxReturn tr WHERE tr.status = :status AND tr.taxYear = :taxYear")
    List<TaxReturn> findByStatusAndTaxYear(@Param("status") TaxReturn.TaxReturnStatus status, 
                                          @Param("taxYear") Integer taxYear);
    
    /**
     * ユーザーIDと申告年の確定申告書数を取得する
     * 
     * @param userId ユーザーID
     * @param taxYear 申告年
     * @return 確定申告書数
     */
    @Query("SELECT COUNT(tr) FROM TaxReturn tr WHERE tr.user.id = :userId AND tr.taxYear = :taxYear")
    long countByUserIdAndTaxYear(@Param("userId") Long userId, @Param("taxYear") Integer taxYear);
    
    /**
     * 指定されたステータスの確定申告書数を取得する
     * 
     * @param status 申告書ステータス
     * @return 確定申告書数
     */
    @Query("SELECT COUNT(tr) FROM TaxReturn tr WHERE tr.status = :status")
    long countByStatus(@Param("status") TaxReturn.TaxReturnStatus status);
    
    /**
     * 収入範囲で確定申告書を検索する
     * 
     * @param minIncome 最小収入
     * @param maxIncome 最大収入
     * @return 該当する確定申告書リスト
     */
    @Query("SELECT tr FROM TaxReturn tr WHERE tr.totalIncome >= :minIncome AND tr.totalIncome <= :maxIncome")
    List<TaxReturn> findByIncomeRange(@Param("minIncome") Double minIncome, @Param("maxIncome") Double maxIncome);
    
    /**
     * IDとユーザーIDで確定申告書を検索する
     * 
     * @param id 確定申告書ID
     * @param userId ユーザーID
     * @return 確定申告書情報（存在しない場合は空）
     */
    Optional<TaxReturn> findByIdAndUserId(Long id, Long userId);
} 