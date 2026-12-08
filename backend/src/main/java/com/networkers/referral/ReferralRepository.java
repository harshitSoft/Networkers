package com.networkers.referral;

import com.networkers.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReferralRepository extends JpaRepository<Referral, Long> {
    List<Referral> findByReceivedByOrderByCreatedAtDesc(User user);
    List<Referral> findByGivenByOrderByCreatedAtDesc(User user);
    Page<Referral> findByReceivedBy(User user, Pageable pageable);
    Page<Referral> findByGivenBy(User user, Pageable pageable);
    Optional<Referral> findByOpenReferralPostAndReceivedBy(OpenReferralPost post, User user);
    @Query("select r.openReferralPost.id from Referral r where r.receivedBy = :user and r.openReferralPost.id in :postIds")
    List<Long> findContactedOpenReferralPostIds(User user, List<Long> postIds);
    long countByStatus(ReferralStatus status);
    long countByGivenBy(User user);
    long countByReceivedBy(User user);
    @Query("select count(r) from Referral r where r.givenBy = :user and month(r.createdAt) = :month and year(r.createdAt) = :year")
    long countGivenByForMonth(User user, int month, int year);
    @Query("select coalesce(sum(coalesce(r.confirmedAmount,r.businessValue,0)),0) from Referral r where r.givenBy=:user and month(r.updatedAt)=:month and year(r.updatedAt)=:year and r.status in (com.networkers.referral.ReferralStatus.CONFIRMED,com.networkers.referral.ReferralStatus.COMPLETED,com.networkers.referral.ReferralStatus.CONVERTED)")
    BigDecimal totalBusinessGivenByForMonth(User user, int month, int year);
    @Query("select coalesce(sum(r.confirmedAmount), 0) from Referral r where r.status in ('CONFIRMED', 'COMPLETED')")
    BigDecimal totalBusinessGenerated();
    @Query("select coalesce(sum(r.confirmedAmount), 0) from Referral r where r.status in ('CONFIRMED', 'COMPLETED') and r.givenBy = :user")
    BigDecimal businessGivenBy(User user);
    @Query("select coalesce(sum(r.confirmedAmount), 0) from Referral r where r.status in ('CONFIRMED', 'COMPLETED') and r.receivedBy = :user")
    BigDecimal businessConvertedBy(User user);
    @Query("select coalesce(sum(coalesce(r.confirmedAmount,r.businessValue,0)),0) from Referral r where r.status in (com.networkers.referral.ReferralStatus.CONFIRMED,com.networkers.referral.ReferralStatus.COMPLETED,com.networkers.referral.ReferralStatus.CONVERTED)")
    BigDecimal totalNetworkBusiness();
    @Query("select coalesce(sum(coalesce(r.confirmedAmount,r.businessValue,0)),0) from Referral r where r.givenBy=:user and r.status in (com.networkers.referral.ReferralStatus.CONFIRMED,com.networkers.referral.ReferralStatus.COMPLETED,com.networkers.referral.ReferralStatus.CONVERTED)")
    BigDecimal totalBusinessGivenBy(User user);
    @Query("select year(r.updatedAt),month(r.updatedAt),coalesce(sum(coalesce(r.confirmedAmount,r.businessValue,0)),0) from Referral r where r.status in (com.networkers.referral.ReferralStatus.CONFIRMED,com.networkers.referral.ReferralStatus.COMPLETED,com.networkers.referral.ReferralStatus.CONVERTED) group by year(r.updatedAt),month(r.updatedAt) order by year(r.updatedAt),month(r.updatedAt)")
    List<Object[]> monthlyNetworkBusiness();
    @Query("select r.givenBy.id, count(r) from Referral r where r.createdAt >= :start and r.createdAt < :end group by r.givenBy.id")
    List<Object[]> referralCountsByGiver(LocalDateTime start, LocalDateTime end);
    @Query("select r.givenBy.id, coalesce(sum(coalesce(r.confirmedAmount,r.businessValue,0)),0) from Referral r where r.updatedAt >= :start and r.updatedAt < :end and r.status in (com.networkers.referral.ReferralStatus.CONFIRMED,com.networkers.referral.ReferralStatus.COMPLETED,com.networkers.referral.ReferralStatus.CONVERTED) group by r.givenBy.id")
    List<Object[]> businessTotalsByGiver(LocalDateTime start, LocalDateTime end);
}
