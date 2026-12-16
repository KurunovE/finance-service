package com.prorenta.financeservice.repository;

import com.prorenta.financeservice.model.entity.Deposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepositRepository extends JpaRepository<Deposit, UUID> {

    Optional<Deposit> findByIdAndUserId(UUID id, UUID userId);

    List<Deposit> findAllByUserId(UUID userId);
}
