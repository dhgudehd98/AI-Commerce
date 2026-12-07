package com.sh.aicommerce.behavior.repository;

import com.sh.aicommerce.entity.MemberBehaviorEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BehaviorEventRepository extends JpaRepository<MemberBehaviorEvent, Long> {
}
