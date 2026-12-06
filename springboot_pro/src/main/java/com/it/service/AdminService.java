package com.it.service;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.it.common.PasswordUtil;
import com.it.entity.Account;
import com.it.entity.Admin;
import com.it.entity.Employee;
import com.it.exception.CustomException;
import com.it.mapper.AdminMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {
    @Resource
    private AdminMapper adminMapper;

    public List<Admin> selectAll (Admin admin){
        return adminMapper.selectAll(admin);
    }

    public Admin selectById(Integer id)
    {
        return adminMapper.selectById(id);
    }


    public void add(Admin admin) {
        String username = admin.getUsername();
        Admin dbAdmin = adminMapper.selectByUsername(username);
        if(dbAdmin != null){
            throw new CustomException("500","账号已存在，请更换别的账号");
        }
        if (StrUtil.isBlank(admin.getName())){
            admin.setName(admin.getUsername());
        }
        if(StrUtil.isBlank(admin.getPassword())){
            admin.setPassword("123");
        }
        // 明文进来的密码，落库前统一换成 BCrypt 密文
        admin.setPassword(PasswordUtil.encode(admin.getPassword()));

        //一定要设置角色
        admin.setRole("ADMIN");//管理员的角色
        adminMapper.insert(admin);

    }

    public Admin login(Account account){
        String username = account.getUsername();
        Admin dbAdmin =  adminMapper.selectByUsername(username);
        if(dbAdmin == null){
            throw new CustomException("500","账号不存在");
        }
        String password = account.getPassword();
        // 用 BCrypt 校验，不再直接比字符串
        if(!PasswordUtil.matches(password, dbAdmin.getPassword())){
            throw new CustomException("500","密码错误");
        }
        // 兜底：万一库里还有明文（老数据 / 手工插的数据），登录成功后顺手升级成密文
        if(!PasswordUtil.isEncoded(dbAdmin.getPassword())){
            dbAdmin.setPassword(PasswordUtil.encode(password));
            adminMapper.updateById(dbAdmin);
        }
        return dbAdmin;
    }



    public void update(Admin admin) {
        // 编辑资料时前端不传 password / role，先取出库里的原记录，用于补全这两个关键字段
        Admin db = adminMapper.selectById(admin.getId());
        if (db != null) {
            // 密码：不传就保持原密文，避免被覆盖成 null
            if (StrUtil.isBlank(admin.getPassword())) {
                admin.setPassword(db.getPassword());
            }
            // 角色：表单里没有这个字段，必须沿用库里的值，否则 Token 里没有 role 会全线 401
            if (StrUtil.isBlank(admin.getRole())) {
                admin.setRole(db.getRole());
            }
        }
        // 传了明文新密码（比如管理员替别人重置），落库前加密；
        // 已经是密文的（个人中心回写、改密码流程）保持原样，不重复加密
        if (StrUtil.isNotBlank(admin.getPassword()) && !PasswordUtil.isEncoded(admin.getPassword())) {
            admin.setPassword(PasswordUtil.encode(admin.getPassword()));
        }
        adminMapper.updateById(admin);
    }

    public PageInfo<Admin> selectPage(Admin admin, Integer pageNum, Integer pageSize)
    {
        PageHelper.startPage(pageNum,pageSize);
        List<Admin> list = adminMapper.selectAll(admin);
        return PageInfo.of(list);
    }

    public void deleteById(Integer id) {
        adminMapper.deleteById(id);
    }

    @Transactional
    public void deleteBatch(List<Integer> ids) {
        for(Integer id : ids){
            this.deleteById(id);
        }

    }


    public void updatePassword(Account account) {
        Integer id = account.getId();
        Admin admin = this.selectById(id);
        if(!PasswordUtil.matches(account.getPassword(), admin.getPassword())){
            //页面传来的密码和数据库里的密文对不上，说明原密码输错了
            throw new CustomException("500","对不起，原密码错误");
        }
        admin.setPassword(PasswordUtil.encode(account.getNewPassword())); //新密码加密后保存
        this.update(admin);
    }
}
