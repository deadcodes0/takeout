package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.ResetPasswordDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        // TODO 后期需要进行md5加密，然后再进行比对
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    /**
     * 新增员工
     * @param employeeDTO
     */
    public void save(EmployeeDTO employeeDTO) {
        // 创建一个新的员工实体对象
        Employee employee = new Employee();

        // 对象属性拷贝：将DTO中的属性值复制到实体对象中
        // 通常DTO用于接收前端参数，Employee是数据库实体类
        BeanUtils.copyProperties(employeeDTO, employee);

        // 设置员工状态：启用（1-正常启用，0-禁用）
        // StatusConstant.ENABLE 是常量，值为1
        employee.setStatus(StatusConstant.ENABLE);

        // 设置初始密码：使用MD5加密算法对默认密码进行加密
        // DEFAULT_PASSWORD通常是"123456"等默认密码
        // getBytes()将字符串转为字节数组，然后进行MD5摘要并转为十六进制字符串
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));

        employeeMapper.insert(employee);
    }

    /**
     * 分页查询
     * @param queryDTO
     * @return
     */
    public PageResult pageQuery(EmployeePageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<Employee> employees = employeeMapper.pageQuery(queryDTO);

        PageResult pageResult = new PageResult();
        pageResult.setTotal(employees.getTotal());
        pageResult.setRecords(employees.getResult());
        return pageResult;
    }

    /**
     * 启用 禁用员工账号
     *
     * @param id
     * @param status
     */
    public void startOrStop(Long id, Integer status) {
        Employee employee = Employee.builder().id(id).status(status).build();
        employeeMapper.update(employee);
    }

    /**
     * 根据id查询用户
     * @param id
     * @return
     */
    public Employee getById(Long id) {
        Employee employee = employeeMapper.getById(id);
        employee.setPassword("***");
        return employee;
    }
    /**
     * 编辑员工信息
     *
     * @param employeeDTO
     */
    public void update(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);

        employeeMapper.update(employee);
    }

    /**
     * 重置密码（忘记密码）
     * @param resetPasswordDTO
     */
    public void resetPassword(ResetPasswordDTO resetPasswordDTO) {
        // 1. 根据用户名查询员工
        Employee employee = employeeMapper.getByUsername(resetPasswordDTO.getUsername());
        
        // 2. 检查员工是否存在
        if (employee == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        
        // 3. 检查账号是否被锁定
        if (employee.getStatus() == StatusConstant.DISABLE) {
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }
        
        // 4. 加密新密码
        String newPassword = DigestUtils.md5DigestAsHex(resetPasswordDTO.getNewPassword().getBytes());
        
        // 5. 更新密码
        Employee updateEmployee = Employee.builder()
                .id(employee.getId())
                .password(newPassword)
                .build();
        employeeMapper.update(updateEmployee);
    }
}
