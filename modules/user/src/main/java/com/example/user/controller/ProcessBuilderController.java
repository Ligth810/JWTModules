package com.example.user.controller;

import com.example.user.pojo.ProcessBuilder.dto.addDto;
import com.example.user.pojo.ProcessBuilder.vo.EnvCheckVo;
import com.example.user.service.PythonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import com.example.user.pojo.ProcessBuilder.vo.addVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/processBuilder")
@Tag(name = "ProcessBuilder调用Python", description = "ProcessBuilder调用Python")
public class ProcessBuilderController {

    @Autowired
    private PythonService pythonService;

    @PostMapping("/add")
    @Operation(summary = "计算两个数之和")
    public addVo add(@RequestBody addDto request) throws Exception {
        double result = pythonService.add(request.getA(), request.getB());
        return addVo.success(request.getA(), request.getB(), result);
    }

    @GetMapping("/check")
    @Operation(summary = "检查Python环境")
    public EnvCheckVo envCheck() {
        boolean available = pythonService.checkEnvironment();
        return available ?
                EnvCheckVo.success("Python环境正常") :
                EnvCheckVo.error("Python环境异常");
    }
}