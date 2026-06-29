package com.student.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Tag(name = "系统管理", description = "数据库备份与恢复接口")
@RestController
@RequestMapping("/api/system")
public class SystemController {

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPass;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    // (9) 数据备份功能
    @Operation(summary = "数据备份", description = "将数据库备份到指定路径的 .sql 文件")
    @PostMapping("/backup")
    public String backup(@RequestParam String path) {
        try {
            // 使用 ProcessBuilder + cmd.exe /c 确保重定向符在 Windows 下生效
            String command = "mysqldump -u" + dbUser + " -p" + dbPass + " student_db > \"" + path + "\"";
            ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", command);
            builder.redirectErrorStream(true);
            Process process = builder.start();

            // 等待命令执行完成
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return "备份成功，文件路径: " + path;
            } else {
                String error = new BufferedReader(new InputStreamReader(process.getInputStream()))
                        .lines().reduce("", (a, b) -> a + "\n" + b);
                return "备份失败（exit=" + exitCode + "）: " + error;
            }
        } catch (Exception e) {
            return "备份失败: " + e.getMessage();
        }
    }

    @Operation(summary = "数据恢复", description = "从指定路径的 .sql 文件恢复数据库")
    @PostMapping("/restore")
    public String restore(@RequestParam String path) {
        try {
            // 使用 ProcessBuilder + cmd.exe /c 确保重定向符在 Windows 下生效
            String command = "mysql -u" + dbUser + " -p" + dbPass + " student_db < \"" + path + "\"";
            ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", command);
            builder.redirectErrorStream(true);
            Process process = builder.start();

            // 等待命令执行完成
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return "恢复成功，数据已从 " + path + " 导入";
            } else {
                String error = new BufferedReader(new InputStreamReader(process.getInputStream()))
                        .lines().reduce("", (a, b) -> a + "\n" + b);
                return "恢复失败（exit=" + exitCode + "）: " + error;
            }
        } catch (Exception e) {
            return "恢复失败: " + e.getMessage();
        }
    }
}
