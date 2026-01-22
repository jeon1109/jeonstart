package com.system.batch.infrastructure.batch.config;

import com.system.batch.application.service.JobParameterDecide;
import com.system.batch.application.service.SaveUserTasklet;
import com.system.batch.domain.model.OrderStatistics;
import com.system.batch.domain.model.User;
import com.system.batch.domain.repository.UserRepository;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcPagingItemReader;
import org.springframework.batch.item.database.Order;
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Configuration
public class UserConfiguration {
    public static final int CHUNK_SIZE = 100;
    private final UserRepository userRepository;
    private final EntityManagerFactory entityManagerFactory;
    private final DataSource dataSource;


    // 컨테이너가 Bean을 주입한다
    public UserConfiguration(UserRepository userRepository,
                             EntityManagerFactory entityManagerFactory, DataSource dataSource) {
        this.userRepository = userRepository;
        this.entityManagerFactory = entityManagerFactory;
        this.dataSource = dataSource;
    }


    @Bean
    public ApplicationRunner printJobNames(JobRegistry jobRegistry) {
        return args -> {
            System.out.println("=== Registered Job Names ===");
            jobRegistry.getJobNames().forEach(System.out::println);
        };
    }

    /**
     * 사용자 배치 Job
     * - 사용자 저장 Step
     * - 사용자 등급 상향 Step
     */
//    @Bean
//    public Step userLevelUpStep(JobRepository jobRepository) {
//
//        return new StepBuilder("userLevelUpStep", jobRepository)
//                .<User, User>chunk(100, transactionManager)
//                .reader(userItemReader())
//                .processor(userItemProcessor())
//                .writer(userItemWriter())
//                .build();
//    }

//     .listener(new LevelUpJobExecutionListener(userRepository))
//            .next(new JobParameterDecide("date")) // 가져온값이 아래의 CONTINUE인지 체크
//            .on(JobParameterDecide.CONTINUE.getName()) // CONTINUE이면 아래의 to메서드 실행
//            .to(this.orderStatisticsStep(null))
//            .build()

    // =========================
    // Step 1: 사용자 저장 (Tasklet)
    // =========================
    @Bean
    public Step saveUserStep(JobRepository jobRepository,
                             PlatformTransactionManager transactionManager) {

        return new StepBuilder("saveUserStep", jobRepository)
                .tasklet(new SaveUserTasklet(userRepository), transactionManager)
                .build();
    }

    // =========================
    // Step 2: 사용자 등급 상향 (Chunk)
    // =========================
    @Bean
    public Step userLevelUpStep(JobRepository jobRepository,
                                PlatformTransactionManager transactionManager) {

        return new StepBuilder("userLevelUpStep", jobRepository)
                .<User, User>chunk(100, transactionManager)
                .reader(userItemReader())
                .processor(userItemProcessor())
                .writer(userItemWriter())
                .build();
    }


    // =========================
    // Reader
    // =========================
    @Bean
    public ItemReader<User> userItemReader() {

        return new JpaPagingItemReaderBuilder<User>()
                .name("userItemReader")
                .queryString("select u from User u")
                .entityManagerFactory(entityManagerFactory)
                .pageSize(100)
                .build();
    }

    // =========================
    // Processor
    // =========================
    @Bean
    public ItemProcessor<User, User> userItemProcessor() {
        return user -> user.availabelLevelUp() ? user : null;
    }

    // =========================
    // Writer
    // =========================
    @Bean
    public ItemWriter<User> userItemWriter() {
        return users -> {
            for (User user : users) {
                user.levelUp();
                userRepository.save(user);
            }
        };
    }

    private ItemReader<? extends OrderStatistics> orderStatisticsItemReader(String date) throws Exception {
        YearMonth yearMonth = YearMonth.parse(date);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("startDate", yearMonth.atDay(1)); // 2021년 8월 1일
        parameters.put("endDate", yearMonth.atEndOfMonth()); // 8월의 마지막 날

        Map<String, Order> sortKey = new HashMap<>();
        sortKey.put("created_date", Order.ASCENDING);

        JdbcPagingItemReader<OrderStatistics> itemReader = new JdbcPagingItemReaderBuilder<OrderStatistics>()
                .dataSource(this.dataSource)
                .rowMapper((resultSet, i) -> OrderStatistics.builder()
                        .amount(resultSet.getString(1))
                        .date(LocalDate.parse(resultSet.getString(2), DateTimeFormatter.ISO_DATE))
                        .build())
                .pageSize(CHUNK_SIZE) // 페이징 설정
                .name("orderStatisticsItemReader")
                .selectClause("sum(amount), created_date")
                .fromClause("orders")
                .whereClause("created_date >= :startDate and created_date <= :endDate")
                .groupClause("created_date")
                .parameterValues(parameters)
                .sortKeys(sortKey)
                .build();

        itemReader.afterPropertiesSet();

        return itemReader;
    }

    private ItemWriter<? super OrderStatistics> orderStatisticsItemWriter(String date) throws Exception {
        YearMonth yearMonth = YearMonth.parse(date);

        String fileName = yearMonth.getYear() + "년_" + yearMonth.getMonthValue() + "월_일별_주문_금액.csv";

        BeanWrapperFieldExtractor<OrderStatistics> fieldExtractor = new BeanWrapperFieldExtractor<>();
        fieldExtractor.setNames(new String[]{"amount", "date"});

        DelimitedLineAggregator<OrderStatistics> lineAggregator = new DelimitedLineAggregator<>();
        lineAggregator.setDelimiter(",");
        lineAggregator.setFieldExtractor(fieldExtractor);

        FlatFileItemWriter<OrderStatistics> itemWriter = new FlatFileItemWriterBuilder<OrderStatistics>()
                .resource(new FileSystemResource("output/" + fileName))
                .lineAggregator(lineAggregator)
                .name("orderStatisticsItemWriter")
                .encoding("UTF-8")
                .headerCallback(writer -> writer.write("total_amount,date"))
                .build();

        itemWriter.afterPropertiesSet();

        return itemWriter;
    }

//    @Bean
//    @JobScope
//    public Step orderStatisticsStep(String date,
//                                    JobRepository jobRepository,
//                                    PlatformTransactionManager transactionManager) throws Exception {
//        return new StepBuilder("orderStatisticsStep", jobRepository)
//                .<OrderStatistics, OrderStatistics>chunk(100, transactionManager)
//                .reader(orderStatisticsItemReader(date))
//                .writer(orderStatisticsItemWriter(date))
//                .build();
//    }

}
