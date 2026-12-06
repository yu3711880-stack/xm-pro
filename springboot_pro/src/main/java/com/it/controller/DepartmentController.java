package com.it.controller;

import com.github.pagehelper.PageInfo;
import com.it.common.Result;
import com.it.entity.Department;
import com.it.service.DepartmentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/department")
public class DepartmentController {
    @Resource
    private DepartmentService departmentService;
    /**
     * 新增数据
     */
    @PostMapping("/add")
    public Result add(@RequestBody Department department){
         departmentService.add(department);
         return Result.success();
    }
    /**
     * 更新数据
     */
    @PutMapping("/update")
    public Result update(@RequestBody Department department)
    {
        departmentService.update(department);
        return Result.success();
    }

    /**
     * 删除单个数据
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id)
    {
        departmentService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除多行数据
     */
    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids)
    {
        departmentService.deleteBatch(ids);
        return Result.success();
    }






/*
 * 查询所有
 */

    @GetMapping("/selectAll")
    public Result selectAll(Department department){
        List<Department> list = departmentService.selectAll(department);
        return  Result.success(list);
    }

/*
* 查询单个
*/
// @PathVariable注解传参是路径传参
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id){
        Department  department = departmentService.selectById(id);
        return  Result.success(department);
    }
// @RequestParam注解传参是拼接传参
    @GetMapping("/selectE")
    public Result selectE(@RequestParam Integer id,@RequestParam String no){
        Department  department = departmentService.selectById(id);
        return  Result.success(department);
    }

//    @GetMapping("/selectList")
//    public Result selectList(Department department){
//        List<Department> list = departmentService.selectList(department);
//        return  Result.success(list);
//    }


/*
*分页查询数据
* pageNum:当前页码
* pageSize:每页的个数

*/

    @GetMapping("/selectPage")
    public Result selectPage(Department department,
                             @RequestParam(defaultValue = "1")Integer pageNum,
                             @RequestParam(defaultValue = "5")Integer pageSize)
    {
        PageInfo<Department> pageInfo = departmentService.selectPage(department,pageNum,pageSize);
        return  Result.success(pageInfo);
    }


}
