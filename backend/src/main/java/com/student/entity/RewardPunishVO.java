package com.student.entity;

import lombok.Data;
import java.time.LocalDate;

@Data
public class RewardPunishVO {
    private Integer id;
    private String studentId;
    private String studentName;
    private String className;
    private String type;
    private String content;
    private LocalDate recordDate;
}
