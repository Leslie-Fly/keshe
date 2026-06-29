package com.student.mapper;

import com.student.entity.Student;
import com.student.entity.StudentVO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    // 基础 CRUD
    int insert(Student student);
    int update(Student student);
    int delete(String id);
    Student selectById(String id);
    
    // (5) 通过视图查询学生详请
    List<StudentVO> selectAllFromView();
    
    // (6) 调用存储过程统计男女生人数
    List<Map<String, Object>> countGenderByProcedure();
}
