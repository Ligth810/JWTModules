package com.example.user.controller;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.utils.ip.AddressUtils;
import com.example.user.pojo.Do.UserDo;
import com.example.user.pojo.Dto.user.RegisterDto;
import com.example.user.pojo.Dto.user.UpdatePasswordDto;
import com.example.user.service.UserService;
import com.example.common.domain.R;
import com.example.common.domain.Result;
import com.example.common.file.FileUtils;
import com.example.common.file.ServletUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

@Validated
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理接口")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/test")
    @Operation(summary = "测试")
    public String test() {
        String ip = com.example.common.utils.ServletUtils.getClientIP();
        String address = AddressUtils.getRealAddressByIP(ip);
        return "当前IP：" + ip + "，当前地址：" + address;
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<String> register(@Valid @RequestBody RegisterDto dto) {
        return userService.register(dto);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public Result<String> logout(@RequestHeader("Authorization") String token) {
        return userService.logout(token);
    }

    @PostMapping("/info")
    @Operation(summary = "获取用户信息")
    public Result<UserDo> getUserInfo() {
        return userService.getUserInfo();
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "更新用户密码")
    public Result<String> updatePassword(UpdatePasswordDto dto, @RequestHeader("Authorization") String token) {
        return userService.updatePassword(dto, token);
    }

    @PostMapping("/exportList")
    @Operation(summary = "导出用户列表")
    public void exportUserList() {
        Page<UserDo> page = userService.selectUserList(null);
        List<UserDo> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response, "用户列表"+ DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)+".xls");
            EasyExcel.write(response.getOutputStream(),UserDo.class)
                    .excelType(ExcelTypeEnum.XLS)
                    //一定要设置true，否则写入结束时不会自动关闭文件流
                    .autoCloseStream(true)
                    .sheet("Sheet1")
                    .doWrite(data);
        }catch (Exception e){
            e.printStackTrace();
            R.serviceException("导出失败",e.getMessage());
        }
    }
}