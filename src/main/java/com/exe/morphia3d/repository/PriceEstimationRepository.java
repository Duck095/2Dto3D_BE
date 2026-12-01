package com.exe.morphia3d.repository;

import com.exe.morphia3d.entity.PriceEstimation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PriceEstimationRepository extends JpaRepository<PriceEstimation, Integer> {
    Optional<PriceEstimation> findById(Integer id);
}
