package com.student.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理所有 SQL 异常（包括 MyBatis 包装后的异常）
     * MyBatis-Spring 抛出 org.mybatis.spring.MyBatisSystemException，
     * 其 cause 链中包含 java.sql.SQLException
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAll(Exception e) {
        // 遍历 cause 链查找 SQL 相关异常
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof SQLIntegrityConstraintViolationException) {
                return handleSQLConstraint((SQLIntegrityConstraintViolationException) cause);
            }
            if (cause instanceof SQLException) {
                String userMessage = parseConstraintError(cause.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(userMessage);
            }
            if (cause instanceof DataIntegrityViolationException) {
                String userMessage = parseConstraintError(cause.getCause() != null
                        ? cause.getCause().getMessage() : cause.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(userMessage);
            }
            if (cause instanceof DuplicateKeyException) {
                String userMessage = parseConstraintError(cause.getCause() != null
                        ? cause.getCause().getMessage() : cause.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(userMessage);
            }
            cause = cause.getCause();
        }

        // 兜底：返回异常消息
        log.error("未分类异常: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("操作失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
    }

    private ResponseEntity<String> handleSQLConstraint(SQLIntegrityConstraintViolationException e) {
        String userMessage = parseConstraintError(e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(userMessage);
    }

    /**
     * 解析 MySQL 约束错误，返回用户可读的中文提示
     */
    private String parseConstraintError(String message) {
        if (message == null) {
            return "数据库操作失败，请检查数据是否完整";
        }

        // 外键约束失败
        if (message.contains("foreign key constraint fails") || message.contains("a foreign key constraint fails")) {
            return parseForeignKeyError(message);
        }

        // 唯一约束 / 主键重复
        if (message.contains("Duplicate entry")) {
            return parseDuplicateError(message);
        }

        // CHECK 约束
        if (message.contains("chk_gender") || (message.contains("gender") && message.contains("check"))) {
            return "性别只能为「男」或「女」";
        }

        // 其他约束错误
        if (message.contains("constraint")) {
            return "数据操作违反数据库约束，请检查数据是否完整（如：是否缺少关联数据）";
        }

        return "数据操作失败: " + message;
    }

    /**
     * 解析外键错误
     */
    private String parseForeignKeyError(String message) {
        try {
            String tableName = "未知表";

            if (message.contains("REFERENCES")) {
                int refIdx = message.lastIndexOf("REFERENCES");
                String afterRef = message.substring(refIdx + 10).trim();
                int backtickStart = afterRef.indexOf('`');
                int backtickEnd = afterRef.indexOf('`', backtickStart + 1);
                if (backtickStart >= 0 && backtickEnd > backtickStart) {
                    tableName = afterRef.substring(backtickStart + 1, backtickEnd);
                }
            }

            switch (tableName) {
                case "student":
                    return "操作失败：该学生不存在，请先在「学生管理」中添加学生信息";
                case "course":
                    return "操作失败：该课程不存在，请先在课程管理中添加课程（或通过 SQL 手动插入）";
                case "clazz":
                    return "操作失败：该班级不存在，请先在「班级管理」中添加班级";
                case "major":
                    return "操作失败：该专业不存在，或该专业下还有班级/数据，无法删除";
                case "department":
                    return "操作失败：该院系不存在，或该院系下还有专业，无法删除";
                default:
                    return "操作失败：关联的「" + tableName + "」数据不存在，请先添加相关数据";
            }
        } catch (Exception e) {
            return "操作失败：存在关联数据约束，请检查数据间的依赖关系（如：录入成绩需先有学生和课程）";
        }
    }

    /**
     * 解析主键/唯一键重复错误
     */
    private String parseDuplicateError(String message) {
        try {
            String value = "未知";
            String key = "";

            int entryStart = message.indexOf("Duplicate entry '");
            if (entryStart >= 0) {
                int valueStart = entryStart + 17;
                int valueEnd = message.indexOf("'", valueStart);
                if (valueEnd > valueStart) {
                    value = message.substring(valueStart, valueEnd);
                }
            }

            int keyStart = message.indexOf("for key '");
            if (keyStart >= 0) {
                int kStart = keyStart + 9;
                int kEnd = message.indexOf("'", kStart);
                if (kEnd > kStart) {
                    key = message.substring(kStart, kEnd);
                }
            }

            if (key.contains("PRIMARY") || key.contains("id")) {
                return "添加失败：ID（" + value + "）已存在，请勿重复添加";
            }
            if (key.contains("name")) {
                return "添加失败：名称「" + value + "」已存在，请勿重复添加";
            }
            return "添加失败：「" + value + "」已存在，请勿重复添加";
        } catch (Exception e) {
            return "添加失败：该记录已存在，请勿重复添加";
        }
    }
}
