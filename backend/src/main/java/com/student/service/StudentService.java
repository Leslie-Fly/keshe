package com.student.service;

import com.student.entity.Student;
import com.student.entity.StudentVO;
import com.student.mapper.GradeMapper;
import com.student.mapper.RewardPunishMapper;
import com.student.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class StudentService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private RewardPunishMapper rewardPunishMapper;

    public int addStudent(Student student) {
        return studentMapper.insert(student);
    }

    public int updateStudent(Student student) {
        Student existing = studentMapper.selectById(student.getId());
        if (existing == null) {
            throw new RuntimeException("该学生（学号：" + student.getId() + "）不存在");
        }
        return studentMapper.update(student);
    }

    @Transactional
    public int deleteStudent(String id) {
        Student existing = studentMapper.selectById(id);
        if (existing == null) {
            throw new RuntimeException("该学生（学号：" + id + "）不存在");
        }
        // 先删子表记录，再删学生（外键约束要求）
        gradeMapper.deleteByStudentId(id);
        rewardPunishMapper.deleteByStudentId(id);
        return studentMapper.delete(id);
    }

    public Student getStudentById(String id) {
        return studentMapper.selectById(id);
    }

    public List<StudentVO> getStudentDetails() {
        return studentMapper.selectAllFromView();
    }

    public List<Map<String, Object>> getGenderStats() {
        return studentMapper.countGenderByProcedure();
    }
}
