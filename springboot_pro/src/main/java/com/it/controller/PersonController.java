package com.it.controller;

import com.it.common.Result;
import com.it.entity.Account;
import com.it.entity.Admin;
import com.it.entity.Employee;
import com.it.service.AdminService;
import com.it.service.EmployeeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 个人中心接口：管理员和员工都能用
 * <p>
 * 注意：这里的 id / role 全部来自 Token（拦截器写入的 request attribute），
 * 不再接受前端传来的 id / role，所以没法通过改请求体去改别人的信息。
 */
@RestController
@RequestMapping("/person")
public class PersonController {

    @Resource
    private EmployeeService employeeService;
    @Resource
    private AdminService adminService;

    /**
     * 查询当前登录人的信息
     */
    @GetMapping("/info")
    public Result info(@RequestAttribute("authId") Integer authId,
                       @RequestAttribute("authRole") String authRole) {
        Account account = "ADMIN".equals(authRole)
                ? adminService.selectById(authId)
                : employeeService.selectById(authId);
        if (account != null) {
            account.setPassword(null); // 不要把密码发给前端
        }
        return Result.success(account);
    }

    /**
     * 修改当前登录人的个人信息
     * 只允许改这几个字段，账号 / 工号 / 部门 / 角色都不允许自己改，避免越权
     */
    @PutMapping("/update")
    public Result update(@RequestBody Employee form,
                         @RequestAttribute("authId") Integer authId,
                         @RequestAttribute("authRole") String authRole) {
        if ("ADMIN".equals(authRole)) {
            Admin db = adminService.selectById(authId);
            db.setName(form.getName());
            db.setAvatar(form.getAvatar());
            adminService.update(db);
        } else {
            Employee db = employeeService.selectById(authId);
            db.setName(form.getName());
            db.setSex(form.getSex());
            db.setAge(form.getAge());
            db.setDescr(form.getDescr());
            db.setAvatar(form.getAvatar());
            employeeService.update(db);
        }
        return Result.success();
    }

    /**
     * 修改当前登录人的密码
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestBody Account form,
                                 @RequestAttribute("authId") Integer authId,
                                 @RequestAttribute("authRole") String authRole) {
        Account account = new Account();
        account.setId(authId);
        account.setRole(authRole);
        account.setPassword(form.getPassword());
        account.setNewPassword(form.getNewPassword());

        if ("ADMIN".equals(authRole)) {
            adminService.updatePassword(account);
        } else {
            employeeService.updatePassword(account);
        }
        return Result.success();
    }
}
