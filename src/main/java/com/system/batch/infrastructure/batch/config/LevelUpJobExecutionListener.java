package com.system.batch.infrastructure.batch.config;

import com.system.batch.domain.model.User;
import com.system.batch.domain.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;

import java.time.Duration;

import java.time.*;
import java.util.Collection;

@Slf4j
public class LevelUpJobExecutionListener implements JobExecutionListener {

    private final UserRepository userRepository;

    public LevelUpJobExecutionListener(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void beforeJob(JobExecution jobExecution) {

    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Collection<User> users = userRepository.findAllByUpdateDate(LocalDate.now());

        long time = 0;
        if (jobExecution.getStartTime() != null && jobExecution.getEndTime() != null) {
            time = Duration.between(
                    jobExecution.getStartTime().toInstant(ZoneOffset.ofHours(9)),
                    jobExecution.getEndTime().toInstant(ZoneOffset.ofHours(9))
            ).toMillis();

            log.info("Job 실행 시간: {} ms", time);
        }

        log.info("회원등급 업데이트 배치 프로그램");
        log.info("--------------------------");
        log.info("총 데이터 처리 {}건, 처리 시간 {}mills", users.size(), time);
    }
}
