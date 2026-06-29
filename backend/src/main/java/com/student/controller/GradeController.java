package com.student.controller;

import com.student.entity.Grade;
import com.student.entity.GradeVO;
import com.student.entity.Student;
import com.student.mapper.GradeMapper;
import com.student.mapper.StudentMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "成绩管理", description = "对应功能(3)：学生成绩的录入与查询")
@RestController
@RequestMapping("/api/grades")
public class GradeController {

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Operation(summary = "录入成绩")
    @PostMapping
    public String addGrade(@RequestBody Grade grade) {
        gradeMapper.insert(grade);
        return "成绩录入成功";
    }

    @Operation(summary = "查询学生成绩（含姓名班级）")
    @GetMapping("/{studentId}")
    public ResponseEntity<?> getGrades(@PathVariable String studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("该学生（学号：" + studentId + "）不存在，请检查学号是否正确");
        }
        List<GradeVO> grades = gradeMapper.selectByStudentIdWithInfo(studentId);
        return ResponseEntity.ok(grades);
    }

    @Operation(summary = "更新成绩")
    @PutMapping
    public String updateGrade(@RequestBody Grade grade) {
        gradeMapper.update(grade);
        return "成绩更新成功";
    }
}
