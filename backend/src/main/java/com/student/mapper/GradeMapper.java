package com.student.mapper;

import com.student.entity.Grade;
import com.student.entity.GradeVO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface GradeMapper {
    int insert(Grade grade);
    List<Grade> selectByStudentId(String studentId);
    List<GradeVO> selectByStudentIdWithInfo(String studentId);
    int update(Grade grade);
    int deleteByStudentId(String studentId);
}
