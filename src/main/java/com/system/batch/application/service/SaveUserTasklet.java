package com.system.batch.application.service;

import com.system.batch.domain.model.Orders;
import com.system.batch.domain.model.User;
import com.system.batch.domain.repository.UserRepository;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SaveUserTasklet implements Tasklet {

    private final int ZERO = 0;
    private final int SIZE = 100;
    private final UserRepository userRepository;

    // tasklet 구현체 만들기
    public SaveUserTasklet(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        List<User> users = createUsers();

        Collections.shuffle(users);

        userRepository.saveAll(users);

        return RepeatStatus.FINISHED;
    }
    // 사용자 생성 (배치 테스트용 데이터 세팅)
    private List<User> createUsers() {
        List<User> users = new ArrayList<>();
        
        // 0부터 100까지 크기를 반복하여
        for (int i = ZERO; i < SIZE; i++) {
            users.add(User.builder()
                    .orders(Collections.singletonList(Orders.builder()
                            .amount(1_000)
                            .createdDate(LocalDate.of(2025,8,1))
                            .itemName("item" +i)
                            .build()))
                    .username("test username" + i)
                    .build());
        }

        // SILVER 등급
        for (int i = ZERO; i < SIZE; i++) {
            users.add(User.builder()
                    .orders(Collections.singletonList(Orders.builder()
                            .amount(200_000)
                            .createdDate(LocalDate.of(2021,9,2))
                            .itemName("item" +i)
                            .build()))
                    .username("test username" + i)
                    .build());
        }

        // GOLD 등급
        for (int i = ZERO; i < SIZE; i++) {
            users.add(User.builder()
                    .orders(Collections.singletonList(Orders.builder()
                            .amount(300_000)
                            .createdDate(LocalDate.of(2021,8,3))
                            .itemName("item" +i)
                            .build()))
                    .username("test username" + i)
                    .build());
        }

        // VIP 등급
        for (int i = ZERO; i < SIZE; i++) {
            users.add(User.builder()
                    .orders(Collections.singletonList(Orders.builder()
                            .amount(500_000)
                            .createdDate(LocalDate.of(2021,8,4))
                            .itemName("item" +i)
                            .build()))
                    .username("test username" + i)
                    .build());
        }

        return users;
    }
}
