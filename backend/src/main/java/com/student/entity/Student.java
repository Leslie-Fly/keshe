package com.student.entity;

import lombok.Data;
import java.time.LocalDate;

@Data
public class Student {
    private String id;
    private String name;
    private String gender;
    private LocalDate birthday;
    private Integer classId;
}
