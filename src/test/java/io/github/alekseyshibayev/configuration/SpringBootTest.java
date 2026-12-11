package io.github.alekseyshibayev.configuration;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;

import io.github.alekseyshibayev.infrastructure.entityfinder.EntityFinder;
import io.github.alekseyshibayev.test_domain.repository.FirstInfoRepository;
import io.github.alekseyshibayev.test_domain.repository.FirstRepository;
import io.github.alekseyshibayev.test_domain.repository.SecondInfoRepository;
import io.github.alekseyshibayev.test_domain.repository.SecondRepository;
import io.github.alekseyshibayev.test_domain.repository.ThirdInfoRepository;
import io.github.alekseyshibayev.test_domain.repository.ThirdRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Testcontainers;


@Slf4j
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource("/test.properties")
@org.springframework.boot.test.context.SpringBootTest(
    classes = {DbTestConfiguration.class}
//    , webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@Testcontainers(disabledWithoutDocker = false)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class SpringBootTest {

    @Autowired
    protected TransactionTemplate transactionTemplate;
    @Autowired
    protected EntityManager entityManager;
    @Autowired
    protected EntityFinder entityFinder;
    /**
     * Repository
     */
    @Autowired
    protected FirstRepository firstRepository;
    @Autowired
    protected FirstInfoRepository firstInfoRepository;
    @Autowired
    protected SecondRepository secondRepository;
    @Autowired
    protected SecondInfoRepository secondInfoRepository;
    @Autowired
    protected ThirdRepository thirdRepository;
    @Autowired
    protected ThirdInfoRepository thirdInfoRepository;

    @PostConstruct
    void init() {
        log.debug("**********     run spring boot test context     **********");
    }

    @BeforeEach
    protected void doBeforeEach() {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            thirdRepository.deleteAllInBatch();
            thirdInfoRepository.deleteAllInBatch();
            secondRepository.deleteAllInBatch();
            secondInfoRepository.deleteAllInBatch();
            firstRepository.deleteAllInBatch();
            firstInfoRepository.deleteAllInBatch();
        });
    }

    @AfterEach
    protected void doAfterEach() {
//        transactionTemplate.executeWithoutResult(transactionStatus -> {
//            thirdInfoRepository.deleteAllInBatch();
//            secondInfoRepository.deleteAllInBatch();
//            firstInfoRepository.deleteAllInBatch();
//
//            thirdRepository.deleteAllInBatch();
//            secondRepository.deleteAllInBatch();
//            firstRepository.deleteAllInBatch();
//
//        });
    }

}