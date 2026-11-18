package com.example.user.pojo.entity;

import lombok.Data;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "user_type" )
@Schema(description = "用户类型表")
public class UserTypeDo implements Serializable {

    private static final long serialVersionUID = 231057951557871049L;
    
    /**
     * 类型代码
     */
    @Schema(description = "类型代码",name="typeDm",implementation = Long.class)
    @TableId
    private Long typeDm;
    /**
     * ID
     */
    @Schema(description = "ID",name="id",implementation = Long.class)
    private Long id;
    /**
     * 类型名称
     */
    @Schema(description = "类型名称",name="typeName",implementation = String.class)
    private String typeName;
}
