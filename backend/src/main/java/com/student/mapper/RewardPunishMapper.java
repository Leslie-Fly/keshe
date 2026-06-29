package com.student.mapper;

import com.student.entity.RewardPunish;
import com.student.entity.RewardPunishVO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface RewardPunishMapper {
    int insert(RewardPunish rp);
    List<RewardPunish> selectByStudentId(String studentId);
    List<RewardPunishVO> selectByStudentIdWithInfo(String studentId);
    int deleteByStudentId(String studentId);
}
