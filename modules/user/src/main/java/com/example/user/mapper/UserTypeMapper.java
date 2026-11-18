package com.example.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.user.pojo.entity.UserTypeDo;

@Mapper
public interface UserTypeMapper extends BaseMapperPlus<UserTypeMapper, UserTypeDo> {

}
