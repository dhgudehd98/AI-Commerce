package com.sh.aicommerce.recommendCandidate.repository;

import com.sh.aicommerce.entity.RecommendationPublication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RecommendationPublicationRepository extends JpaRepository<RecommendationPublication, Long> {

    @Modifying
    @Query(value = """
        INSERT INTO recommendation_publication (id, active_batch_id)
        VALUES (:id, :batchId)
        ON DUPLICATE KEY UPDATE active_batch_id = GREATEST(active_batch_id, :batchId)
        """, nativeQuery = true)
    void publish(@Param("id") long id, @Param("batchId") long batchId);

    @Query("""
    select rp.activeBatchId
    from RecommendationPublication rp
    where rp.id = :publicationId
    """)
    Optional<Long> findActiveBatchId(@Param("publicationId") Long publicationId);
}
