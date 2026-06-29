package com.student.controller;

import com.student.entity.Department;
import com.student.entity.Major;
import com.student.entity.Clazz;
import com.student.mapper.BasicInfoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "基础信息管理", description = "对应功能(1)：院系、专业、班级的管理")
@RestController
@RequestMapping("/api/basic")
public class BasicInfoController {

    @Autowired
    private BasicInfoMapper basicInfoMapper;

    @Operation(summary = "添加院系")
    @PostMapping("/dept")
    public String addDept(@RequestBody Department dept) {
        basicInfoMapper.insertDept(dept);
        return "院系添加成功";
    }

    @Operation(summary = "查询所有院系")
    @GetMapping("/depts")
    public List<Department> getDepts() {
        return basicInfoMapper.selectAllDepts();
    }

    @Operation(summary = "删除院系")
    @DeleteMapping("/dept/{id}")
    public String deleteDept(@PathVariable Integer id) {
        int rows = basicInfoMapper.deleteDept(id);
        if (rows == 0) {
            return "院系不存在，可能已被删除";
        }
        return "院系删除成功";
    }

    @Operation(summary = "添加专业")
    @PostMapping("/major")
    public String addMajor(@RequestBody Major major) {
        basicInfoMapper.insertMajor(major);
        return "专业添加成功";
    }

    @Operation(summary = "查询所有专业")
    @GetMapping("/majors")
    public List<Major> getMajors() {
        return basicInfoMapper.selectAllMajors();
    }

    @Operation(summary = "删除专业")
    @DeleteMapping("/major/{id}")
    public String deleteMajor(@PathVariable Integer id) {
        int rows = basicInfoMapper.deleteMajor(id);
        if (rows == 0) {
            return "专业不存在，可能已被删除";
        }
        return "专业删除成功";
    }

    @Operation(summary = "添加班级")
    @PostMapping("/clazz")
    public String addClazz(@RequestBody Clazz clazz) {
        basicInfoMapper.insertClazz(clazz);
        return "班级添加成功";
    }

    @Operation(summary = "查询所有班级", description = "可以看到触发器自动更新的人数")
    @GetMapping("/clazzes")
    public List<Clazz> getClazzes() {
        return basicInfoMapper.selectAllClazzes();
    }

    @Operation(summary = "删除班级")
    @DeleteMapping("/clazz/{id}")
    public String deleteClazz(@PathVariable Integer id) {
        int rows = basicInfoMapper.deleteClazz(id);
        if (rows == 0) {
            return "班级不存在，可能已被删除";
        }
        return "班级删除成功";
    }
}
