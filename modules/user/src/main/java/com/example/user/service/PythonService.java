package com.example.user.service;

import com.example.common.processBuilder.PythonConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PythonService {

    private final PythonConfig pythonConfig;

    public double add(double a, double b) throws Exception {
        // 检查是否启用
        if (!pythonConfig.isEnabled()) {
            throw new RuntimeException("Python计算服务未启用");
        }

        // 构建命令
        ProcessBuilder pb = new ProcessBuilder(pythonConfig.getInterpreter(), pythonConfig.getScriptPath());
        Process process = pb.start();

        // 发送参数
        try (OutputStream os = process.getOutputStream()) {
            os.write((a + "\n" + b + "\n").getBytes());
            os.flush();
        }

        // 读取结果
        String output = readOutput(process.getInputStream());
        String error = readOutput(process.getErrorStream());

        // 等待完成
        process.waitFor(pythonConfig.getTimeoutSeconds(), java.util.concurrent.TimeUnit.SECONDS);

        if (!error.isEmpty()) {
            throw new RuntimeException("Python错误: " + error);
        }
        return parseResult(output);
    }

    public boolean checkEnvironment() {
        try {
            Process process = new ProcessBuilder(pythonConfig.getInterpreter(), "--version").start();
            return process.waitFor(3, java.util.concurrent.TimeUnit.SECONDS) && process.exitValue() == 0;
        } catch (Exception e) {
            log.error("Python环境检查失败: {}", e.getMessage());
            return false;
        }
    }

    private String readOutput(InputStream stream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private double parseResult(String output) {
        // 解析格式: "a + b = result"
        String[] parts = output.split("=");
        if (parts.length >= 2) {
            return Double.parseDouble(parts[1].trim());
        }
        throw new RuntimeException("无法解析结果: " + output);
    }
}