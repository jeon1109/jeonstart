package com.system.batch.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_grade")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserGrade {
    @Id
    private Long userId;

    private String grade;
}
