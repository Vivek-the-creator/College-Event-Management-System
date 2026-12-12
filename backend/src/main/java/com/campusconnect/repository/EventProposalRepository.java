package com.campusconnect.repository;

import com.campusconnect.entity.EventProposalEntity;
import com.campusconnect.entity.EventProposalEntity.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface EventProposalRepository extends JpaRepository<EventProposalEntity, String> {

    List<EventProposalEntity> findByStatusAndEndDateBefore(EventStatus status, Instant cutoff);

    @Query("SELECT e.status, COUNT(e) FROM EventProposalEntity e GROUP BY e.status")
    List<Object[]> countByStatus();

    @Query("SELECT e.category, COUNT(e) FROM EventProposalEntity e GROUP BY e.category")
    List<Object[]> countByCategory();
}
