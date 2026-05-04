package com.travel.agent.repository;

import com.travel.agent.entity.TravelPlanHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TravelPlanHistoryRepository extends JpaRepository<TravelPlanHistory, Long> {

    List<TravelPlanHistory> findByUserIdOrderByCreatedAtDesc(Long userId);

    Page<TravelPlanHistory> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<TravelPlanHistory> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
}
