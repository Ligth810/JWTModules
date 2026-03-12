package com.example.auth.pojo.ProcessBuilder.vo;

import lombok.Data;

@Data
public class addVo {
    private Double a;
    private Double b;
    private Double result;

    public static addVo success(Double a, Double b, Double result) {
        addVo response = new addVo();
        response.setA(a);
        response.setB(b);
        response.setResult(result);
        return response;
    }
}