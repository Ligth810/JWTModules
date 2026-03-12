package com.example.auth.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.auth.pojo.user.Do.UserDo;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapperPlus<UserMapper, UserDo> {

    /**
     *@Description 查询用户列表
     *@param
     *@author 黄家力
     *@date 2026/3/10 10:41
     *@return
     */
    @Select("SELECT * FROM user")
    Page<UserDo> selectUserList(Page<UserDo> page);
}