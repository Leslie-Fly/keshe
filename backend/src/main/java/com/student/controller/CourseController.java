package com.student.controller;

import com.student.entity.Course;
import com.student.mapper.CourseMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "课程管理", description = "课程信息的增删改查")
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseMapper courseMapper;

    @Operation(summary = "查询课程列表")
    @GetMapping
    public List<Course> getCourses() {
        return courseMapper.selectAll();
    }

    @Operation(summary = "添加课程")
    @PostMapping
    public String add(@RequestBody Course course) {
        courseMapper.insert(course);
        return "课程添加成功";
    }

    @Operation(summary = "更新课程")
    @PutMapping("/{id}")
    public String update(@PathVariable Integer id, @RequestBody Course course) {
        course.setId(id);
        courseMapper.update(course);
        return "课程更新成功";
    }

    @Operation(summary = "删除课程")
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Integer id) {
        int rows = courseMapper.delete(id);
        if (rows == 0) {
            return "课程不存在，可能已被删除";
        }
        return "课程删除成功";
    }
}
