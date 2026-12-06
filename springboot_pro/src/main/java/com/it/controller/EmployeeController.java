package com.it.controller;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.it.common.Result;
import com.it.entity.Employee;
import com.it.exception.CustomException;
import com.it.service.EmployeeService;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import com.github.pagehelper.PageInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

@RestController
@RequestMapping("/employee")
public class EmployeeController {
    @Resource
    private EmployeeService employeeService;
    /**
     * 新增数据
     */
    @PostMapping("/add")
    public Result add(@RequestBody Employee employee){
         employeeService.add(employee);
         return Result.success();
    }
    /**
     * 更新数据
     */
    @PutMapping("/update")
    public Result update(@RequestBody Employee employee)
    {
        employeeService.update(employee);
        return Result.success();
    }

    /**
     * 删除单个数据
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id)
    {
        employeeService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除多行数据
     */
    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids)
    {
        employeeService.deleteBatch(ids);
        return Result.success();
    }






/*
 * 查询所有
 */

    @GetMapping("/selectAll")
    public Result selectAll(Employee employee){
        List<Employee> list = employeeService.selectAll(employee);
        return  Result.success(list);
    }

/*
* 查询单个
*/
// @PathVariable注解传参是路径传参
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id){
        Employee  employee = employeeService.selectById(id);
        return  Result.success(employee);
    }
// @RequestParam注解传参是拼接传参
    @GetMapping("/selectE")
    public Result selectE(@RequestParam Integer id,@RequestParam String no){
        Employee  employee = employeeService.selectById(id);
        return  Result.success(employee);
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
    public Result selectPage(Employee employee,
                             @RequestParam(defaultValue = "1")Integer pageNum,
                             @RequestParam(defaultValue = "5")Integer pageSize)
    {
        PageInfo<Employee> pageInfo = employeeService.selectPage(employee,pageNum,pageSize);
        return  Result.success(pageInfo);
    }

    /**
     *  导出excel
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws Exception {
       //拿到所有的员工数据
       List<Employee> employeeList = employeeService.selectAll(null);
       //2.构建一个ExcelWrite
        //在内存操作，写出到浏览器
        ExcelWriter writer = ExcelUtil.getWriter(true);
        //设置中文表头
        writer.addHeaderAlias("username","账号");
        writer.addHeaderAlias("name","名称");
        writer.addHeaderAlias("sex","性别");
        writer.addHeaderAlias("no","工号");
        writer.addHeaderAlias("age","年龄");
        writer.addHeaderAlias("descr","个人介绍");
        writer.addHeaderAlias("departmentName","部门");

        // 默认的，未添加alias的属性也会写出，如果想只写出加了别名的字段，可以调用此方法排除之
        writer.setOnlyAlias(true);
        //写出数据到writer
        writer.write(employeeList,true);
        //设置输出的文件名称
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName = URLEncoder.encode("员工信息", "UTF-8");
        // filename 给老浏览器兜底，filename* 按 RFC 5987 明确声明 UTF-8，Chrome/Edge/Firefox 会优先用后者
        response.setHeader("Content-Disposition",
                "attachment;filename=" + fileName + ".xlsx;filename*=UTF-8''" + fileName + ".xlsx");
        //写出到输出流  并关闭writer
        ServletOutputStream os = response.getOutputStream();
        writer.flush(os);
        writer.close();

    }

    /**
     * 从Excel导入数据
     * <p>
     * 校验放在 Service.importAll 里：整批要么全成功、要么一行都不写，
     * 失败时把「第几行、什么问题」一次性返回给前端，而不是抛个 500 让人猜。
     */
    @PostMapping("/import")
    public Result imp(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new CustomException("500", "请选择要导入的 Excel 文件");
        }
        String fileName = file.getOriginalFilename();
        String lower = fileName == null ? "" : fileName.toLowerCase();
        if (!lower.endsWith(".xlsx") && !lower.endsWith(".xls")) {
            throw new CustomException("500", "只支持 .xlsx 或 .xls 格式的 Excel 文件");
        }
        //1.拿到输入流，构建Reader
        InputStream inputStream = file.getInputStream();
        ExcelReader reader = ExcelUtil.getReader(inputStream);
        //2.读取excel里面的数据
        reader.addHeaderAlias("账号","username");
        reader.addHeaderAlias("名称","name");
        reader.addHeaderAlias("性别","sex");
        reader.addHeaderAlias("工号","no");
        reader.addHeaderAlias("年龄","age");
        reader.addHeaderAlias("个人介绍","descr");
        reader.addHeaderAlias("部门","departmentName");

        List<Employee> employeeList = reader.readAll(Employee.class);
        //3.写入数据库（含部门名反查、重复校验、事务）
        int count = employeeService.importAll(employeeList);
        return Result.success(count);

    }

}
