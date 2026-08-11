package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.UserNotLoginException;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressBookServiceImpl implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    private static final Integer IS_DEFAULT = 1;

    /**
     * 获取当前登录用户ID，未登录则抛异常
     */
    private Long getCurrentUserId() {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }
        return userId;
    }

    /**
     * 查询地址并校验是否属于当前用户，否则抛异常
     */
    public AddressBook getOwnedAddressOrThrow(Long addressBookId) {
        Long userId = getCurrentUserId();   // 内部获取，无需传参
        AddressBook addr = addressBookMapper.getById(addressBookId);
        if (addr == null || !addr.getUserId().equals(userId)) {
            throw new AddressBookBusinessException("地址不存在或不属于当前用户");
        }
        return addr;
    }

    /**
     * 新增地址
     * @param addressBook
     */
    public void addAddress(AddressBook addressBook) {
        Long userId = getCurrentUserId();

        addressBook.setUserId(userId);
        Long count = addressBookMapper.count(userId);
        if (count == 0) {
            //第一个新增的地址设为默认
            addressBook.setIsDefault(1);
        } else {
            addressBook.setIsDefault(0);
        }
        addressBookMapper.insert(addressBook);
    }

    /**
     * 查询当前登录用户的所有地址信息
     * @return List<AddressBook>
     */
    public List<AddressBook> list() {
        Long userId = getCurrentUserId();
        return addressBookMapper.list(userId);
    }

    /**
     * 根据id修改地址
     * @param addressBook
     */
    public void update(AddressBook addressBook) {
        AddressBook existing = getOwnedAddressOrThrow(addressBook.getId());//校验地址
        // 强制覆盖 userId，防止篡改
        addressBook.setUserId(existing.getUserId());
        addressBookMapper.update(addressBook);
    }

    /**
     * 根据id查询地址
     * @param addressId
     * @return
     */
    public AddressBook getById(Long addressId) {
        return getOwnedAddressOrThrow(addressId);
    }

    /**
     * 设置默认地址
     * @param addressBookId
     */
    @Transactional
    public void setDefaultAddr(Long addressBookId) {
        Long userId = getCurrentUserId();
        //校验地址是否属于当前用户
        getOwnedAddressOrThrow(addressBookId);

        //清除该用户所有旧默认地址
        addressBookMapper.clearDefaultAddrByUserId(userId);
        //设置新默认地址
        AddressBook newDefault = AddressBook.builder()
                .id(addressBookId)
                .isDefault(IS_DEFAULT).build();
        addressBookMapper.update(newDefault);
    }

    /**
     * 根据id删除地址
     * @param addressId
     */
    public void deleteById(Long addressId) {
        getOwnedAddressOrThrow(addressId); //校验地址 不需要返回值
        addressBookMapper.deleteById(addressId);
    }
}
