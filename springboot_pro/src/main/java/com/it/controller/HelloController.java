package com.it.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.it.common.CaptchaService;
import com.it.common.JwtUtil;
import com.it.common.LoginGuard;
import com.it.common.Result;
import com.it.entity.Account;
import com.it.entity.Article;
import com.it.entity.Department;
import com.it.entity.Employee;
import com.it.exception.CustomException;
import com.it.service.AdminService;
import com.it.service.ArticleService;
import com.it.service.DepartmentService;
import com.it.service.EmployeeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
public class HelloController {
    @Resource
    private EmployeeService employeeService;
    @Resource
    private AdminService adminService;

    @Resource
    private ArticleService articleService;

    @Resource
    private DepartmentService departmentService;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private CaptchaService captchaService;

    @Resource
    private LoginGuard loginGuard;

    @RequestMapping("/hello")
    public Result hello(String name){
        return Result.success("hello " + name) ;
    }



    /**
     * 管理员/员工登录
     * <p>
     * 三道关卡，顺序不能乱：
     * 1. 图形验证码：一次性，错了不记失败次数（否则别人乱输验证码就能把你账号锁死）；
     * 2. 锁定检查：连续失败已达上限，直接拒绝，连密码都不校验；
     * 3. 账号密码校验：失败一次计数 +1，成功则清零。
     * 通过后签发带 jti 的 JWT，返回 { token, user }。
     */
    @PostMapping("/login")
    public Result login(@RequestBody Account account){
        String role = account.getRole();
        String username = account.getUsername();
        if(!"ADMIN".equals(role) && !"EMP".equals(role)){
            throw new CustomException("500","非法输入");
        }
        if(StrUtil.isBlank(username)){
            throw new CustomException("500","请输入账号");
        }

        // 1. 验证码
        if(!captchaService.verify(account.getCaptchaUuid(), account.getCaptcha())){
            throw new CustomException("500","验证码错误或已过期，请点击图片重新获取");
        }

        // 2. 是否已被锁定
        loginGuard.checkLocked(role, username);

        // 3. 账号密码校验：失败要计数，成功要清零
        Account result;
        try {
            result = "ADMIN".equals(role) ? adminService.login(account) : employeeService.login(account);
        } catch (CustomException e) {
            long left = loginGuard.onFail(role, username);
            if (left > 0) {
                throw new CustomException(e.getCode(), e.getMsg() + "，还可尝试 " + left + " 次");
            }
            throw new CustomException(e.getCode(),
                    e.getMsg() + "，账号已锁定 " + loginGuard.getLockMinutes() + " 分钟");
        }
        loginGuard.onSuccess(role, username);

        // 签发 Token 后再把密码抹掉，避免密码回传给前端
        String token = jwtUtil.createToken(result);
        result.setPassword(null);

        Map<String,Object> map = new HashMap<>();
        map.put("token", token);
        map.put("user", result);
        return Result.success(map);
    }


    /**
     * 员工注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody Employee employee){
        employeeService.register(employee);
        return Result.success();
    }



    /* 修改密码已迁移到 PersonController 的 /person/password：
       原接口从请求体里取 id / role，普通员工可以把别人的密码改掉，属于越权漏洞，已删除。 */

    /**
     * 首页概览
     * <p>
     * 首页要给管理员和员工都展示，但 /employee、/article、/admin 都是 ADMIN 专属接口，
     * 员工直接调会 403。所以这里单独做一个双方都能访问的汇总接口，只返回数量和后端算好的聚合结果。
     * 管理员额外拿到管理员数量和最新 5 篇文章。
     */
    @GetMapping("/overview")
    public Result overview(@RequestAttribute("authRole") String authRole) {
        Map<String, Object> map = new LinkedHashMap<>();

        List<Employee> employees = employeeService.selectAll(null);
        List<Department> departments = departmentService.selectAll(null);
        // selectAll 是按 id 倒序查的，图表按部门 id 正序展示更自然
        departments.sort(Comparator.comparing(Department::getId));

        map.put("employeeCount", employees.size());
        map.put("departmentCount", departments.size());
        map.put("articleCount", articleService.countAll());

        // 各部门人数：以部门表为准，这样“暂时没人”的部门也会出现
        Map<String, Long> countByName = employees.stream()
                .filter(e -> StrUtil.isNotBlank(e.getDepartmentName()))
                .collect(Collectors.groupingBy(Employee::getDepartmentName, Collectors.counting()));
        List<Map<String, Object>> departmentStats = new ArrayList<>();
        for (Department department : departments) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", department.getName());
            item.put("count", countByName.getOrDefault(department.getName(), 0L));
            departmentStats.add(item);
        }
        long noDepartment = employees.stream().filter(e -> StrUtil.isBlank(e.getDepartmentName())).count();
        if (noDepartment > 0) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", "未分配");
            item.put("count", noDepartment);
            departmentStats.add(item);
        }
        map.put("departmentStats", departmentStats);

        // 最新已发布文章：两种角色都给（员工也要能点进文章，阅读量才有来源）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        List<Map<String, Object>> latest = new ArrayList<>();
        for (Article article : articleService.selectLatest(5)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", article.getId());
            item.put("title", article.getTitle());
            item.put("img", article.getImg());
            item.put("authorName", article.getAuthorName());
            item.put("time", article.getTime() == null ? "" : article.getTime().format(formatter));
            latest.add(item);
        }
        map.put("latestArticles", latest);

        // 管理员专属：管理员数量 + 待审核数
        if ("ADMIN".equals(authRole)) {
            map.put("adminCount", adminService.selectAll(null).size());
            // 待审核文章数：首页给管理员一个提醒入口
            map.put("pendingCount", articleService.countByStatus(0));
        }

        return Result.success(map);
    }

    @GetMapping("/barData")
    public Result getBarData(){
        Map<String,Object> map = new HashMap<>();
        List<Employee> employeeList = employeeService.selectAll(null);
        Set<String> departmentNameList = employeeList.stream().map(Employee::getDepartmentName).collect(Collectors.toSet());
        map.put("department",departmentNameList); //x轴数据
        List<Long> countList = new ArrayList<>();
        for (String departmentName : departmentNameList) {
            //统计这个部门下面员工的数量
            long count = employeeList.stream().filter(employee -> employee.getDepartmentName().equals(departmentName)).count();
            countList.add(count);
        }
        map.put("count",countList);  //y轴员工数量的数据
        return Result.success(map);
    }

    @GetMapping("/lineData")
    public Result getLineData(){
        Map<String,Object> map = new HashMap<>();
        Date date = new Date();
        //起始时间 = 当前时间-6天（包含当天一共 7 天；-7 会变成 8 天）
        DateTime start = DateUtil.offsetDay(date, -6);
        List<DateTime> dateTimeList = DateUtil.rangeToList(start, date, DateField.DAY_OF_YEAR);
        //rangeToList 返回的已经是升序，直接转字符串即可，保证 x 轴和 count 一一对应
        List<String> dateStrList = dateTimeList.stream().map(dateTime -> DateUtil.format(dateTime, "MM月dd日"))
                .collect(Collectors.toList());

        map.put("date",dateStrList); //x轴数据

        List<Integer> countList = new ArrayList<>();
        for (DateTime day : dateTimeList) {
            String dayFormat = DateUtil.formatDate(day); //2025-09-23
            //获取当天所有发布的文章的数量
            Integer count = articleService.selectCountByDate(dayFormat);
            countList.add(count);

        }
        map.put("count",countList);  //y轴发布文章的数量
        return Result.success(map);
    }





}
