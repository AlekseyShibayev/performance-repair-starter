package io.github.alekseyshibayev.test_domain.repository;

import io.github.alekseyshibayev.test_domain.entity.SecondInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface SecondInfoRepository extends JpaRepository<SecondInfo, Long>, JpaSpecificationExecutor<SecondInfo> {
}