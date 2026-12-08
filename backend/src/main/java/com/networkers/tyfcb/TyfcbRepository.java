package com.networkers.tyfcb;

import com.networkers.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TyfcbRepository extends JpaRepository<Tyfcb, Long> {
    @Query("select t from Tyfcb t join fetch t.thankYouTo recipient left join fetch recipient.chapter join fetch t.receivedBy sender left join fetch sender.chapter left join fetch t.referral where t.receivedBy = :user order by t.submittedAt desc")
    List<Tyfcb> findGivenBy(@Param("user") User user);
    @Query("select t from Tyfcb t join fetch t.thankYouTo recipient left join fetch recipient.chapter join fetch t.receivedBy sender left join fetch sender.chapter left join fetch t.referral where t.thankYouTo = :user order by t.submittedAt desc")
    List<Tyfcb> findReceivedBy(@Param("user") User user);
    boolean existsByReferralId(Long referralId);
}
