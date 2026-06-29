package com.student.entity;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RewardPunish {
    private Integer id;
    private String studentId;
    private String type; // 奖励/惩罚
    private String content;
    private LocalDate recordDate;
}
