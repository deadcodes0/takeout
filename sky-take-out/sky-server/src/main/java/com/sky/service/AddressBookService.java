package com.sky.service;

import com.sky.entity.AddressBook;
import java.util.List;

public interface AddressBookService {
    /**
     * 增加地址
     * @param addressBook
     */
    void addAddress(AddressBook addressBook);

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    List<AddressBook> list();

    /**
     * 根据id修改地址
     * @param addressBook
     */
    void update(AddressBook addressBook);

    /**
     * 根据id获取地址
     * @param id
     * @return
     */
    AddressBook getById(Long id);


    /**
     * 设置默认地址
     * @param addressBookId
     */
    void setDefaultAddr(Long addressBookId);

    /**
     * 根据id删除地址
     * @param id
     */
    void deleteById(Long id);

    /**
     * 查询地址并校验是否属于当前用户，否则抛异常
     * @param addressBookId
     * @return
     */
    AddressBook getOwnedAddressOrThrow(Long addressBookId);
}
