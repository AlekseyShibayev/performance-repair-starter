package io.github.alekseyshibayev.test_domain.repository;

import io.github.alekseyshibayev.test_domain.entity.First;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface FirstRepository extends JpaRepository<First, Long>, JpaSpecificationExecutor<First> {
}