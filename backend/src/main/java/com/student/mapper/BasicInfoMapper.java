package com.student.mapper;

import com.student.entity.Department;
import com.student.entity.Major;
import com.student.entity.Clazz;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BasicInfoMapper {
    // 部门管理
    int insertDept(Department dept);
    List<Department> selectAllDepts();
    int deleteDept(Integer id);

    // 专业管理
    int insertMajor(Major major);
    List<Major> selectAllMajors();
    int deleteMajor(Integer id);

    // 班级管理
    int insertClazz(Clazz clazz);
    List<Clazz> selectAllClazzes();
    int deleteClazz(Integer id);
}
