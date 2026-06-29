package com.student.controller;

import com.student.entity.RewardPunish;
import com.student.entity.RewardPunishVO;
import com.student.entity.Student;
import com.student.mapper.RewardPunishMapper;
import com.student.mapper.StudentMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "奖惩管理", description = "对应功能(4)：学生奖惩记录的管理")
@RestController
@RequestMapping("/api/rewards")
public class RewardPunishController {

    @Autowired
    private RewardPunishMapper rewardPunishMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Operation(summary = "添加奖惩记录")
    @PostMapping
    public String add(@RequestBody RewardPunish rp) {
        rewardPunishMapper.insert(rp);
        return "奖惩记录添加成功";
    }

    @Operation(summary = "查询奖惩记录")
    @GetMapping("/{studentId}")
    public ResponseEntity<?> get(@PathVariable String studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("该学生（学号：" + studentId + "）不存在，请检查学号是否正确");
        }
        List<RewardPunishVO> records = rewardPunishMapper.selectByStudentIdWithInfo(studentId);
        return ResponseEntity.ok(records);
    }
}
