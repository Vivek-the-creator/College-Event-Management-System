package com.campusconnect.repository;

import com.campusconnect.entity.CampusPointTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CampusPointTransactionRepository extends JpaRepository<CampusPointTransactionEntity, String> {

    List<CampusPointTransactionEntity> findByUserIdOrderByCreatedAtDesc(String userId);

    @Query("SELECT COALESCE(SUM(c.points), 0) FROM CampusPointTransactionEntity c WHERE c.userId = :userId")
    Integer sumPointsByUserId(@Param("userId") String userId);
}
