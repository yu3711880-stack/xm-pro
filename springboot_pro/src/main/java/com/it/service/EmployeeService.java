package com.it.service;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.it.common.PasswordUtil;
import com.it.entity.Account;
import com.it.entity.Department;
import com.it.entity.Employee;
import com.it.exception.CustomException;
import com.it.mapper.DepartmentMapper;
import com.it.mapper.EmployeeMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class EmployeeService {

    @Resource
    private EmployeeMapper employeeMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    public  List<Employee> selectAll(Employee employee){
        return  employeeMapper.selectAll(employee);

    }

    public Employee selectById(Integer id)
    {
        return employeeMapper.selectById(id);
    }

    public void add(Employee employee) {
        String username = employee.getUsername(); //获取员工账号
        Employee dbEmployee = employeeMapper.selectByUsername(username); //在数据库中查账号是否已经存在
        if(dbEmployee != null){ //账号已存在，请更换别的账号
            throw new CustomException("500","账号已存在，请更换别的账号");
        }
        // 工号在表里有唯一索引（UNIQUE KEY no），重复会抛数据库异常，这里提前拦一下给出友好提示
        if(employee.getNo() != null && !employee.getNo().isEmpty()){
            Employee dEmployee = employeeMapper.selectByNo(employee.getNo());
            if(dEmployee != null){
                throw new CustomException("500","工号已存在");
            }
        }

        if(StrUtil.isBlank(employee.getPassword())){ //如果密码没填
            employee.setPassword("123"); //设置默认密码123
        }
        // 明文进来的密码，落库前统一换成 BCrypt 密文
        employee.setPassword(PasswordUtil.encode(employee.getPassword()));

        if(StrUtil.isBlank(employee.getName())){ //如果名字没填
            employee.setName(employee.getUsername());  //设置默认名称
        }



        //一定要设置角色
        employee.setRole("EMP");//员工的角色
        employeeMapper.insert(employee);

    }

    /**
     * Excel 批量导入员工
     * <p>
     * 三条规则：
     * 1. 整批要么全成功、要么一行都不写（@Transactional），避免导到一半失败留下半套数据；
     * 2. 出错时把所有问题行一次性列出来，用户改完重导，不用试一次改一条；
     * 3. Excel 里只有「部门」名称没有 id，这里按名称反查，查不到就报错，而不是静默存成空部门。
     *
     * @return 实际导入的条数
     */
    @Transactional
    public int importAll(List<Employee> list) {
        if (list == null || list.isEmpty()) {
            throw new CustomException("500", "Excel 里没有数据，请从第 2 行开始填写");
        }
        List<String> errors = new ArrayList<>();
        Set<String> fileUsernames = new HashSet<>();
        Set<String> fileNos = new HashSet<>();
        // 第 1 行是表头，所以数据从第 2 行开始算
        for (int i = 0; i < list.size(); i++) {
            Employee e = list.get(i);
            int row = i + 2;
            String username = StrUtil.trim(e.getUsername());
            String no = StrUtil.trim(e.getNo());
            if (StrUtil.isBlank(username)) {
                errors.add("第 " + row + " 行：账号不能为空");
                continue;
            }
            if (StrUtil.isBlank(no)) {
                errors.add("第 " + row + " 行：工号不能为空");
                continue;
            }
            e.setUsername(username);
            e.setNo(no);
            if (!fileUsernames.add(username)) {
                errors.add("第 " + row + " 行：文件里账号 " + username + " 重复出现");
            }
            if (!fileNos.add(no)) {
                errors.add("第 " + row + " 行：文件里工号 " + no + " 重复出现");
            }
            if (employeeMapper.selectByUsername(username) != null) {
                errors.add("第 " + row + " 行：账号 " + username + " 在系统里已存在");
            }
            if (employeeMapper.selectByNo(no) != null) {
                errors.add("第 " + row + " 行：工号 " + no + " 在系统里已存在");
            }
            String deptName = StrUtil.trim(e.getDepartmentName());
            if (StrUtil.isNotBlank(deptName)) {
                Department dept = departmentMapper.selectByName(deptName);
                if (dept == null) {
                    errors.add("第 " + row + " 行：部门「" + deptName + "」不存在，请先到部门管理里创建");
                } else {
                    e.setDepartmentId(dept.getId());
                }
            }
        }
        if (!errors.isEmpty()) {
            // 最多列 8 条，避免提示框长得没法看
            int show = Math.min(errors.size(), 8);
            String msg = "整批未导入：" + String.join("；", errors.subList(0, show));
            if (errors.size() > show) {
                msg += "；等共 " + errors.size() + " 处问题";
            }
            // 最常见的误操作：把导出的文件原样导回来。这里直接点明“导入是新增”
            boolean allExists = errors.stream().allMatch(m -> m.contains("已存在"));
            if (allExists) {
                msg += "。导入只会新增员工，不覆盖已有记录；要修改现有员工请直接在列表里编辑";
            }
            throw new CustomException("500", msg);
        }
        for (Employee e : list) {
            // 复用单条新增：默认密码、BCrypt 加密、角色 EMP、名称兜底都在里面
            this.add(e);
        }
        return list.size();
    }

    public void update(Employee employee) {
        // 编辑资料时前端不传 password / role，先取出库里的原记录，用于补全这两个关键字段
        Employee db = employeeMapper.selectById(employee.getId());
        // 同上：改成别人已经在用的工号会触发唯一索引冲突，先校验（排除自己）
        if(employee.getNo() != null && !employee.getNo().isEmpty()){
            Employee dEmployee = employeeMapper.selectByNo(employee.getNo());
            if(dEmployee != null && !dEmployee.getId().equals(employee.getId())){
                throw new CustomException("500","工号已存在");
            }
        }
        if (db != null) {
            // 密码：不传就保持原密文，避免被覆盖成 null
            if (StrUtil.isBlank(employee.getPassword())) {
                employee.setPassword(db.getPassword());
            }
            // 角色：表单里没有这个字段，必须沿用库里的值。
            // 否则 role 变 null，登录签发的 Token 就没有 role，后续请求全部 401
            if (StrUtil.isBlank(employee.getRole())) {
                employee.setRole(db.getRole());
            }
        }
        // 传了明文新密码（管理员替员工改密码），加密后落库；已是密文的保持原样，不重复加密
        if (StrUtil.isNotBlank(employee.getPassword()) && !PasswordUtil.isEncoded(employee.getPassword())) {
            employee.setPassword(PasswordUtil.encode(employee.getPassword()));
        }
        employeeMapper.updateById(employee);
    }

//    public List<Employee> selectList(Employee employee)
//    {
//        System.out.println(employee);
//        return null;
//    }

    public PageInfo<Employee> selectPage(Employee employee,Integer pageNum,Integer pageSize)
    {
        PageHelper.startPage(pageNum,pageSize);
        List<Employee> list = employeeMapper.selectAll(employee);
        return PageInfo.of(list);
    }


    public void deleteById(Integer id) {
        employeeMapper.deleteById(id);
    }

    @Transactional
    public void deleteBatch(List<Integer> ids) {
        for(Integer id : ids){
            this.deleteById(id);
        }

    }

   

    public Employee login(Account account) {
        String username = account.getUsername();//账号
        Employee dbEmployee = employeeMapper.selectByUsername(username);
        if (dbEmployee == null) { //没查询到这个用户，没有这个账号
            throw new CustomException("500", "账号不存在");
        }
        String password = account.getPassword();//密码
        // 用 BCrypt 校验，不再直接比字符串
        if(!PasswordUtil.matches(password, dbEmployee.getPassword())){
            throw new CustomException("500","密码错误");

        }
        // 兜底：万一库里还有明文（老数据 / 手工插的数据），登录成功后顺手升级成密文
        if(!PasswordUtil.isEncoded(dbEmployee.getPassword())){
            dbEmployee.setPassword(PasswordUtil.encode(password));
            employeeMapper.updateById(dbEmployee);
        }
        return dbEmployee;

    }



    public void register(Employee employee) {
        String username = employee.getUsername();
        Employee dbEmployee = employeeMapper.selectByUsername(username);
        if(dbEmployee != null){ //账号已存在，请更换别的账号
            throw new CustomException("500","账号已存在，请更换别的账号");
        }
        Employee dEmployee = employeeMapper.selectByNo(employee.getNo());
        if(dEmployee != null){
            throw new CustomException("500","工号已存在");
        }

        if(StrUtil.isBlank(employee.getPassword())){ //如果密码没填
            employee.setPassword("123"); //设置默认密码123
        }
        // 明文进来的密码，落库前统一换成 BCrypt 密文
        employee.setPassword(PasswordUtil.encode(employee.getPassword()));

        if(StrUtil.isBlank(employee.getName())){ //如果名字没填
            employee.setName(employee.getUsername());  //设置默认名称
        }

        //一定要设置角色
        employee.setRole("EMP");//员工的角色
        employeeMapper.insert(employee);

    }

    public void updatePassword(Account account) {
        Integer id = account.getId();
        Employee employee = this.selectById(id);
        if(!PasswordUtil.matches(account.getPassword(), employee.getPassword()))
        {
            throw new CustomException("500","对不起，原密码错误");
        }
        employee.setPassword(PasswordUtil.encode(account.getNewPassword()));
        this.update(employee);
    }
}
