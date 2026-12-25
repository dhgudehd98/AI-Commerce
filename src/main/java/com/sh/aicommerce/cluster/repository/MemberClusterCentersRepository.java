package com.sh.aicommerce.cluster.repository;

import com.sh.aicommerce.entity.MemberClusterCenters;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface MemberClusterCentersRepository extends JpaRepository<MemberClusterCenters, Long> {

    List<MemberClusterCenters> findByModelKeyInOrderByRequestedK(Collection<String> keys);

    @Query("""
            select m.modelKey from MemberClusterCenters m
            join MemberClusterConfig c on c.id = m.clusterConfigId
            join MemberClusterEvaluation e on e.id = c.evaluationId
            where e.toAt <= :cutoff and m.embeddingModel = :model
            order by e.toAt desc, m.id desc limit 1
            """)
    String latestWeeklyKey(@Param("cutoff") java.time.LocalDateTime cutoff, @Param("model") String model);

    @Query("select max(m.modelKey) from MemberClusterCenters m where m.requestedK = :k "
            + "and m.modelKey between :legacy and :upper")
    String latestKey(@Param("k") int k, @Param("legacy") String legacy, @Param("upper") String upper);
}
