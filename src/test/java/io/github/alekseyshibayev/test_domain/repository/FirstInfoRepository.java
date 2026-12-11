package io.github.alekseyshibayev.test_domain.repository;

import io.github.alekseyshibayev.test_domain.entity.FirstInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface FirstInfoRepository extends JpaRepository<FirstInfo, Long>, JpaSpecificationExecutor<FirstInfo> {
}