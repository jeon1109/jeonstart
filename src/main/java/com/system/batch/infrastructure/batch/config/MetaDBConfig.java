package com.system.batch.infrastructure.batch.config;

import ch.qos.logback.classic.spi.ConfiguratorRank;
import org.springframework.boot.autoconfigure.batch.BatchDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class MetaDBConfig {

    @Bean(name = "metaDataSource")
    @BatchDataSource // ⭐ 이거 중요: 배치 메타 DB로 지정
    @ConfigurationProperties(prefix = "spring.datasource-meta")
    public DataSource metaDBSource() {
        // 메타 데이터 생성
        return DataSourceBuilder.create().build();
    }

//    @Primary
//    @Bean
//    public PlatformTransactionManager metaTransactionManager() {
//        // Spring Batch 테스트/실행에서 “메타데이터 DB(배치 테이블)”
//        // 트랜잭션을 잡아주는 핵심 부품
//        return new DataSourceTransactionManager(metaDBSource());
//    }



}
