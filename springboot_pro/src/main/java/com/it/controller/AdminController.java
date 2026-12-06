package com.it.controller;

import com.github.pagehelper.PageInfo;
import com.it.common.Result;
import com.it.entity.Admin;
import com.it.entity.Employee;
import com.it.service.AdminService;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Resource
    private AdminService adminService;
    /**
     * 新增数据
     */
    @PostMapping("/add")
    public Result add(@RequestBody Admin admin){
         adminService.add(admin);
         return Result.success();
    }
    /**
     * 更新数据
     */
    @PutMapping("/update")
    public Result update(@RequestBody Admin admin)
    {
        adminService.update(admin);
        return Result.success();
    }

    /**
     * 删除单个数据
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id)
    {
        adminService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除多行数据
     */
    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids)
    {
        adminService.deleteBatch(ids);
        return Result.success();
    }






/*
 * 查询所有
 */

    @GetMapping("/selectAll")
    public Result selectAll(Admin admin){
        List<Admin> list = adminService.selectAll(admin);
        return  Result.success(list);
    }

/*
* 查询单个
*/
// @PathVariable注解传参是路径传参
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id){
        Admin admin= adminService.selectById(id);
        return  Result.success(admin);
    }
// @RequestParam注解传参是拼接传参
    @GetMapping("/selectE")
    public Result selectE(@RequestParam Integer id,@RequestParam String no){
        Admin admin = adminService.selectById(id);
        return  Result.success(admin);
    }

//    @GetMapping("/selectList")
//    public Result selectList(Employee employee){
//        List<Employee> list = employeeService.selectList(employee);
//        return  Result.success(list);
//    }


/*
*分页查询数据
* pageNum:当前页码
* pageSize:每页的个数

*/

    @GetMapping("/selectPage")
    public Result selectPage(Admin admin,
                             @RequestParam(defaultValue = "1")Integer pageNum,
                             @RequestParam(defaultValue = "5")Integer pageSize)
    {
        PageInfo<Admin> pageInfo = adminService.selectPage(admin,pageNum,pageSize);
        return  Result.success(pageInfo);
    }


}
