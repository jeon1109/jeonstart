package com.system.batch.infrastructure.batch.config;

import com.system.batch.domain.model.UserGrade;
import com.system.batch.domain.model.UserTest;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.*;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class UserGradeBatchConfig {

    private final EntityManagerFactory emf;

    @Bean
    public Job userGradeJob(JobRepository jobRepository, Step userGradeStep) {
        return new JobBuilder("userGradeJob", jobRepository)
                // ⭐ 매번 다른 JobInstance로 실행되게 해줌 (중복 실행 문제 완화)
                .incrementer(new RunIdIncrementer())
                .start(userGradeStep)
                .build();
    }

    @Bean
    public Step userGradeStep(JobRepository jobRepository,
                              PlatformTransactionManager transactionManager,
                              ItemReader<UserTest> userReader,
                              ItemProcessor<UserTest, UserGrade> userProcessor,
                              ItemWriter<UserGrade> userWriter) {

        return new StepBuilder("userGradeStep", jobRepository)
                // ⭐ chunk(100) = 100개 단위 트랜잭션/커밋
                .<UserTest, UserGrade>chunk(100, transactionManager)
                .reader(userReader)
                .processor(userProcessor)
                .writer(userWriter)
                .build();
    }

    @Bean
    public JpaPagingItemReader<UserTest> userReader() {
        JpaPagingItemReader<UserTest> reader = new JpaPagingItemReader<>();
        reader.setName("userReader");
        reader.setEntityManagerFactory(emf);
        reader.setQueryString("select u from User u order by u.id");
        reader.setPageSize(100);
        return reader;
    }

    @Bean
    public ItemProcessor<UserTest, UserGrade> userProcessor() {
        return user -> {
            String grade = (user.getPoint() >= 1000) ? "GOLD"
                    : (user.getPoint() >= 500) ? "SILVER"
                    : "BRONZE";
            return new UserGrade(user.getId(), grade);
        };
    }

    @Bean
    public JpaItemWriter<UserGrade> userWriter() {
        JpaItemWriter<UserGrade> writer = new JpaItemWriter<>();
        writer.setEntityManagerFactory(emf);
        return writer;
    }
}