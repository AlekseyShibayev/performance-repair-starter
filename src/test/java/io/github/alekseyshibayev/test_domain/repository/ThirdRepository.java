package io.github.alekseyshibayev.test_domain.repository;

import io.github.alekseyshibayev.test_domain.entity.Third;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface ThirdRepository extends JpaRepository<Third, Long>, JpaSpecificationExecutor<Third> {
}