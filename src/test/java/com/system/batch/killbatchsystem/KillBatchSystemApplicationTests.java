package com.system.batch.killbatchsystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.PlatformTransactionManager;


import static org.assertj.core.api.Assertions.assertThat;



@SpringBootTest(
        classes = { KillBatchSystemApplicationTests.TestBatchConfig.class },
        properties = "spring.batch.job.enabled=false"
)
@SpringBatchTest
class KillBatchSystemApplicationTests {

    @Autowired JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    @Qualifier("testJob") // @Bean public Job testJob(...) 의 이름
    Job testJob;

    @BeforeEach
    void setUp() {
        jobLauncherTestUtils.setJob(testJob);
    }

    @Test
    void testJob_runs() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addString("run.id", "junit-1") // 식별 파라미터
                .toJobParameters();

        JobExecution execution = jobLauncherTestUtils.launchJob(params);

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(execution.getExitStatus().getExitCode())
                .isEqualTo(ExitStatus.COMPLETED.getExitCode());
    }

    @TestConfiguration
    static class TestBatchConfig {

        @Bean
        public Job testJob(JobRepository jobRepository, Step testStep) {
            return new JobBuilder("testJob", jobRepository)
                    .start(testStep)
                    .build();
        }

        @Bean
        public Step testStep(JobRepository jobRepository,
                             PlatformTransactionManager txManager) {
            return new StepBuilder("testStep", jobRepository)
                    .tasklet((contribution, chunkContext) -> {
                        // 여기 원하는 테스트용 로직 넣으면 됨 (로그, 카운트, 파일 생성 등)
                        return RepeatStatus.FINISHED;
                    }, txManager)
                    .build();
        }
    }

}
