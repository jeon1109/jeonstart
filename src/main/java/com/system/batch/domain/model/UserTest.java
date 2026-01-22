package com.system.batch.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_point")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserTest {
    @Id
    private Long id;

    private String name;

    private int point;
}
