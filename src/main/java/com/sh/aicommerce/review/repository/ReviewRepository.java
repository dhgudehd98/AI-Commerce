package com.sh.aicommerce.review.repository;

import com.sh.aicommerce.entity.Review;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByOrderItemId(Long orderItemId);

    interface ActiveReviewSummary {
        long getReviewCount();
        Double getAverageRating();
    }

    @Query("""
            select count(r) as reviewCount, avg(r.rating) as averageRating
            from Review r
            where r.productVariant.id = :variantId and r.status = 'ACTIVE'
            """)
    ActiveReviewSummary summarizeActiveReviews(@Param("variantId") Long variantId);

    @Query("""
            select r
            from Review r
            join fetch r.orderItem oi
            join fetch oi.productOption
            where r.productVariant.id = :variantId and r.status = 'ACTIVE'
            order by r.createdAt desc, r.id desc
            """)
    List<Review> findRecentActiveReviews(@Param("variantId") Long variantId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    select r
    from Review r
    where r.orderItem.id = :orderItemId
      and r.editUsed = false
      and r.status = 'ACTIVE'
    """)
    Optional<Review> reviewUpdateForUpdate(@Param("orderItemId")Long orderItemId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    select r
    from Review r
    where r.orderItem.id = :orderItemId
      and r.status = 'ACTIVE'
    """)
    Optional<Review> reviewDeleteForUpdate(@Param("orderItemId")Long orderItemId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    select r
    from Review r
    where r.orderItem.id = :orderItemId
      and r.rewriteUsed = false
      and r.status = 'DELETED'
    """)
    Optional<Review> reviewReWriteForUpdate(@Param("orderItemId")Long orderItemId);

    @Query("""
    select r
    from Review r
    join fetch r.orderItem oi
    join fetch oi.productOption po
    join fetch po.productVariant pv
    where
     r.id = :reviewId
    """)
    Optional<Review> findByIdWithProductOption(@Param("reviewId")Long reviewId);
}
