package com.it.service;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.it.entity.Account;
import com.it.entity.Department;
import com.it.exception.CustomException;
import com.it.mapper.DepartmentMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    @Resource
    private DepartmentMapper departmentMapper;

    public  List<Department> selectAll(Department department){
        return  departmentMapper.selectAll(department);

    }

    public Department selectById(Integer id)
    {
        return departmentMapper.selectById(id);
    }

    public void add(Department department) {

        departmentMapper.insert(department);

    }

    public void update(Department department) {
        departmentMapper.updateById(department);
    }

//    public List<Department> selectList(Department department)
//    {
//        System.out.println(department);
//        return null;
//    }

    public PageInfo<Department> selectPage(Department department,Integer pageNum,Integer pageSize)
    {
        PageHelper.startPage(pageNum,pageSize);
        List<Department> list = departmentMapper.selectAll(department);
        return PageInfo.of(list);
    }


    public void deleteById(Integer id) {
        departmentMapper.deleteById(id);
    }

    @Transactional
    public void deleteBatch(List<Integer> ids) {
        for(Integer id : ids){
            this.deleteById(id);
        }

    }

   






}
