package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AddressBookMapper {

    /**
     * 新增地址
     * @param addressBook
     */
    void insert(AddressBook addressBook);

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    @Select("SELECT * FROM address_book WHERE user_id = #{userId}")
    List<AddressBook> list(Long userId);

    /**
     * 获取记录数
     * @param userId
     * @return
     */
    @Select("SELECT COUNT(*) FROM address_book WHERE user_id = #{userId}")
    Long count(Long userId);

    /**
     * 根据id修改地址
     * @param addressBook
     */
    void update(AddressBook addressBook);

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    @Select("SELECT * FROM address_book WHERE id = #{id}")
    AddressBook getById(Long id);

    /**
     * 根据多个条件查询 AddressBook
     * @param conditions
     */
    AddressBook getByConditions(AddressBook conditions);

    /**
     * 清除所有默认地址
     * @param userId
     */
    @Update("UPDATE address_book SET is_default = 0 WHERE user_id = #{userId} AND is_default = 1")
    void clearDefaultAddrByUserId(Long userId);

    /**
     * 根据id删除地址
     * @param id
     */
    @Delete("DELETE FROM address_book WHERE id = #{id}")
    void deleteById(Long id);


}
