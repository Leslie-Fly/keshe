package com.student.mapper;

import com.student.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CourseMapper {
    List<Course> selectAll();
    int insert(Course course);
    int update(Course course);
    int delete(Integer id);
}
