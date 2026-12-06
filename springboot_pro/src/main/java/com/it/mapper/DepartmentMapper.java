package com.it.mapper;

import com.it.entity.Department;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DepartmentMapper {

    void insert(Department department);

    List<Department> selectAll(Department department);

@Select("select * from department where id=#{id}")
   Department selectById(Integer id);

    /** 按部门名称反查（Excel 导入时只有部门名，没有 id） */
    @Select("select * from department where name=#{name} limit 1")
    Department selectByName(String name);

    void updateById(Department department);

    @Delete("delete from `department` where id =#{id}")
    void deleteById(Integer id);


}
