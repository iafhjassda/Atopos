package com.univ.grade.mapper;

import com.univ.grade.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 系统用户 Mapper 接口
 */
public interface UserMapper {

    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser findByUsername(String username);

    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    SysUser findById(Long id);

    @Select("""
            <script>
            SELECT id, username, real_name, role, status, phone, email, create_time, last_login_time
            FROM sys_user
            <where>
              <if test="keyword != null and keyword != ''">
                AND (username LIKE CONCAT('%', #{keyword}, '%') OR real_name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="role != null and role != ''"> AND role = #{role} </if>
            </where>
            ORDER BY id
            LIMIT #{offset}, #{size}
            </script>
            """)
    List<SysUser> page(@Param("keyword") String keyword, @Param("role") String role,
                       @Param("offset") int offset, @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_user
            <where>
              <if test="keyword != null and keyword != ''">
                AND (username LIKE CONCAT('%', #{keyword}, '%') OR real_name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="role != null and role != ''"> AND role = #{role} </if>
            </where>
            </script>
            """)
    long count(@Param("keyword") String keyword, @Param("role") String role);

    @Insert("""
            INSERT INTO sys_user(username, password, real_name, role, status, phone, email)
            VALUES(#{username}, #{password}, #{realName}, #{role}, #{status}, #{phone}, #{email})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    @Update("""
            UPDATE sys_user SET real_name=#{realName}, role=#{role}, status=#{status},
            phone=#{phone}, email=#{email} WHERE id=#{id}
            """)
    int update(SysUser user);

    @Update("UPDATE sys_user SET password=#{password} WHERE id=#{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("UPDATE sys_user SET last_login_time=NOW() WHERE id=#{id}")
    int updateLastLogin(Long id);

    @Delete("DELETE FROM sys_user WHERE id=#{id}")
    int delete(Long id);
}

