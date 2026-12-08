package com.group.save.repository;

import com.group.save.entity.DepositHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DepositHistoryRepository
        extends JpaRepository<DepositHistory, Long> {

    List<DepositHistory> findByDepositPublicIdOrderByChangedAtDesc(
            UUID publicId
    );
}