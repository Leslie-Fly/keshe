package com.student.controller;

import com.student.entity.Student;
import com.student.entity.StudentVO;
import com.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "学生管理", description = "学生信息的增删改查及统计接口")
@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Operation(summary = "添加学生", description = "新增一名学生信息")
    @PostMapping
    public String add(@RequestBody Student student) {
        studentService.addStudent(student);
        return "添加成功";
    }

    @Operation(summary = "删除学生", description = "根据学号删除学生")
    @DeleteMapping("/{id}")
    public String delete(@PathVariable String id) {
        try {
            studentService.deleteStudent(id);
            return "删除成功";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    @Operation(summary = "更新学生", description = "根据学号更新学生信息")
    @PutMapping("/{id}")
    public String update(@PathVariable String id, @RequestBody Student student) {
        student.setId(id);
        try {
            studentService.updateStudent(student);
            return "更新成功";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    @Operation(summary = "查询学生", description = "根据学号查询学生信息")
    @GetMapping("/{id}")
    public Student getById(@PathVariable String id) {
        return studentService.getStudentById(id);
    }

    @Operation(summary = "查询详情", description = "从视图中查询所有学生的详细信息（含院系班级）")
    @GetMapping("/details")
    public List<StudentVO> getDetails() {
        return studentService.getStudentDetails();
    }

    @Operation(summary = "性别统计", description = "调用存储过程统计各专业的男女生人数")
    @GetMapping("/stats")
    public List<Map<String, Object>> getStats() {
        return studentService.getGenderStats();
    }
}
