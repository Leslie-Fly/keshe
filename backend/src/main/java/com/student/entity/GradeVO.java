package com.student.entity;

import lombok.Data;

@Data
public class GradeVO {
    private Integer id;
    private String studentId;
    private String studentName;
    private String className;
    private Integer courseId;
    private Double score;
}
