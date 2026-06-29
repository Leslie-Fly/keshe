package com.student.entity;
import lombok.Data;

@Data
public class Grade {
    private Integer id;
    private String studentId;
    private Integer courseId;
    private Double score;
}
