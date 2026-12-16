<template>
  <div >
    <!-- 头部开始  -->
    <div style="height: 60px;background-color: #1fb698;display: flex;align-items: center">
      <div style="width: 200px;flex-shrink: 0;display:flex; align-items:center;padding-left: 20px">
        <img style="width:40px " src="@/assets/ROBOT_TXT.png">
        <span style="font-size: 20px;color: white; white-space: nowrap;">
          员工内部文章管理系统
        </span>

      </div>
      <div style="flex:1"></div>
      <div style="width: fit-content;display: flex;align-items: center;padding-right: 10px">
        <img :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" style="width: 30px;height:30px;border-radius: 50%">
       <span style="color: white;margin-left: 5px">{{data.user.name}}</span>

      </div>
    </div>
    <!-- 头部结束  -->

    <!-- 下面部分开始 -->
    <div style="display: flex;">
      <!-- 左侧导航菜单开始 -->
      <div style="width:200px;border-right: 1px solid #ddd;min-height: calc(100vh - 60px)">
        <el-menu router :default-active="router.currentRoute.value.path" :default-openeds="['1-3']" style="border: 0">
          <el-menu-item index="/manage/home">
            <el-icon><HomeFilled /></el-icon>
           <span>首页</span>
          </el-menu-item>

          <el-menu-item index="/manage/data">
            <el-icon><DataLine /></el-icon>
            <span >数据统计</span>
          </el-menu-item>

          <el-menu-item index="/manage/postList">
            <el-icon><Reading /></el-icon>
            <span>文章广场</span>
          </el-menu-item>

          <el-menu-item index="/manage/article" v-if="isAdmin">
            <el-icon><Document /></el-icon>
            <span >文章管理</span>
          </el-menu-item>

          <el-menu-item index="/manage/myArticle" v-if="!isAdmin">
            <el-icon><EditPen /></el-icon>
            <span>我的文章</span>
          </el-menu-item>

          <el-menu-item index="/manage/department" v-if="isAdmin">
            <el-icon><OfficeBuilding /></el-icon>
            <span>部门管理</span>
          </el-menu-item>

          <el-sub-menu index="1" v-if="isAdmin">
            <template #title>
              <el-icon><User /></el-icon>
              <span >用户管理</span>
            </template>
            <el-menu-item index="/manage/admin">管理员信息</el-menu-item>
            <el-menu-item index="/manage/employee">员工信息</el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/manage/person">
            <el-icon><UserFilled /></el-icon>
            <span>个人信息</span>
          </el-menu-item>

          <el-menu-item index="/manage/password">
            <el-icon><Lock /></el-icon>
            <span>修改密码</span>
          </el-menu-item>


          <el-menu-item @click="logout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </el-menu-item>


        </el-menu>
      </div>
      <!-- 左侧导航菜单结束 -->

      <!-- 右侧主体内容开始 -->
      <div style="flex:1;width: 0;background-color: #f0eded;padding: 10px ">
        <RouterView @updateUser="updateUser"></RouterView>
      </div>


      <!-- 右侧主体内容结束 -->

    </div>

    <!-- 下面部分结束 -->


  </div>


</template>


<script setup>

import router from "@/router/index.js";
import request from "@/utils/request.js";
import {reactive, computed} from "vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-pro-user') || '{}')
})

// 只有管理员才看得到 文章 / 部门 / 用户管理 菜单
const isAdmin = computed(() => data.user.role === 'ADMIN')

const logout = () =>{
  // 先让后端把当前 Token 拉黑（服务端立即失效），再清本地缓存。
  // 即使这个请求失败（比如 Token 已过期、后端没开），本地也要照常退出。
  request.post('/logout').catch(() => {}).finally(() => {
    localStorage.removeItem('xm-pro-token')//清除 Token
    localStorage.removeItem('xm-pro-user')//清除当前登录用户的数据缓存
    location.href = '/Login' //退出到登录页面
  })
}

const updateUser = () =>{
  data.user = JSON.parse(localStorage.getItem('xm-pro-user') || '{}')
}
</script>

<style>
.el-menu .is-active {
  background-color: #e6ecf7 !important; /*`!important`：强制最高优先级，强行覆盖别的同属性样式 */
}

.el-sub-menu__title {
  background-color: white !important;
}
</style>