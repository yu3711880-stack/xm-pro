
<template>
  <div class="login-container">
    <div class="login-box">
    <div style="padding: 30px 30px; background-color: white;margin-left: 92px;margin-bottom: 200px;border-radius:5px;box-shadow:0 0 10px rgba(0,0,0,0.2)  " >
      <el-form ref="formRef" :rules="data.rules" :model="data.form" style="width: 300px">
        <h3 style="margin-top: 20px;font-size: 20px;color: #0066bc; text-align: center">欢迎登录后台管理系统</h3>
        <el-form-item prop="username">
          <el-input v-model="data.form.username" placeholder="请输入账号" prefix-icon="User"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input show-password v-model="data.form.password" placeholder="请输入密码" prefix-icon="Lock"></el-input>
        </el-form-item>
        <el-form-item prop="role">
          <el-select v-model="data.form.role" style="width: 100%" size="large">
            <el-option value="ADMIN" label="管理员"></el-option>
            <el-option value="EMP" label="员工"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="captcha">
          <div style="display: flex; align-items: center; gap: 8px; width: 100%">
            <el-input v-model="data.form.captcha" placeholder="请输入验证码" maxlength="4" style="flex: 1"/>
            <img :src="data.captchaImg" alt="验证码" title="看不清？点击换一张" @click="refreshCaptcha"
                 style="width: 110px; height: 40px; cursor: pointer; border-radius: 4px; border: 1px solid #dcdfe6"/>
          </div>
        </el-form-item>
        <div>
          <el-button @click="login" size="large" style="width: 100%"  type="primary">登录</el-button>
        </div>
        <div style="text-align:right">还没有账号？ <a style="color:blue;text-decoration: none "  href="/register">请注册</a></div>
      </el-form>
    </div>

    </div>
  </div>
</template>

<script setup>

import {onMounted, reactive,ref} from "vue";
import {useRoute, useRouter} from "vue-router";
import {User,Lock} from "@element-plus/icons-vue";
import {ElMessage} from "element-plus";
import request from "@/utils/request.js"
const route = useRoute()
const router = useRouter()
const data=reactive({
  form:{role:'ADMIN', captcha:'', captchaUuid:''},
  captchaImg:'',
  rules:{
    username:[
      {required:true,message:'请输入账号',trigger:'blur'}
    ],
    password:[
      {required:true,message:'请输入密码',trigger:'blur'}
    ],
    captcha:[
      {required:true,message:'请输入验证码',trigger:'blur'}
    ],
  }
})
const formRef = ref()

// 获取验证码：后端把验证码文本存 Redis（5 分钟），图片以 base64 返回
const refreshCaptcha = () =>{
  request.get('/captcha').then(res =>{
    if(res.code === '200'){
      data.form.captchaUuid = res.data.uuid
      data.captchaImg = res.data.img
      data.form.captcha = ''
    }
  })
}

onMounted(() => refreshCaptcha())

const login =() =>{
  formRef.value.validate((valid) =>{
    if(valid){
      request.post('/login',data.form).then(res =>{
        if(res.code ==="200"){ //登陆成功
          // 存 Token 和用户信息，后续每个请求都会带上 Token
          localStorage.setItem('xm-pro-token',res.data.token)
          localStorage.setItem('xm-pro-user',JSON.stringify(res.data.user))
          ElMessage.success('登录成功')
          // 被守卫拦下来的，登录后送回原来要去的页面；正常登录就去首页
          const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/manage/home'
          setTimeout(()=>{
            router.push(redirect)
          },500)

        }
        else{
          ElMessage.error(res.msg)
          // 验证码是一次性的，不管失败原因是什么都换一张，避免用户反复提交同一个码
          refreshCaptcha()
        }
      })
    }
  })
}

</script>

<style scoped>
  .login-container{
    height: 100vh;
    overflow: hidden;
    background-image:url("@/assets/ddl.png") ;
    background-size:cover ;
    background-position: 620px 0;
  }

  .login-box{
    width: 50%;
    height: 100%;
    display: flex;
    align-items: center;
    left:0;
    position:absolute;
  }
</style>

