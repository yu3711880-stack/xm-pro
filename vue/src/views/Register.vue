
<template>
  <div class="login-container">
    <div class="login-box">
    <div style="padding: 30px 30px; background-color: white;margin-left: 92px;margin-bottom: 200px;border-radius:5px;box-shadow:0 0 10px rgba(0,0,0,0.2)  " >
      <el-form ref="formRef" :rules="data.rules" :model="data.form" style="width: 300px">
        <h3 style="margin-top: 20px;font-size: 20px;color: #0066bc; text-align: center">欢 迎 注 册</h3>
        <el-form-item prop="username">
          <el-input v-model="data.form.username" placeholder="请输入账号" prefix-icon="User"></el-input>
        </el-form-item>
        <el-form-item prop="no">
          <el-input v-model="data.form.no" placeholder="请输入工号" prefix-icon="User"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input show-password v-model="data.form.password" placeholder="请输入密码" prefix-icon="Lock"></el-input>
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input show-password v-model="data.form.confirmPassword" placeholder="请确认密码" prefix-icon="Lock"></el-input>
        </el-form-item>
        <div>
          <el-button @click="register" size="large" style="width: 100%"  type="primary">注册</el-button>
        </div>
        <div style="text-align:right">已有账号？ <a style="color:blue;text-decoration: none "  href="/Login">请登录</a></div>
      </el-form>
    </div>

    </div>
  </div>
</template>

<script setup>

import {reactive,ref} from "vue";
import {User,Lock} from "@element-plus/icons-vue";
import {ElMessage} from "element-plus";
import request from "@/utils/request.js"

const validatePass = (rule , value, callback) => {
  if (value === '') {
    callback(new Error('请再次确认密码'))
  } else if (value !== data.form.password) {
    callback(new Error("两次密码不一致!"))
  } else {
    callback()
  }
}


const data=reactive({
  form:{},
  rules:{
    username:[
      {required:true,message:'请输入账号',trigger:'blur'}
    ],
    password:[
      {required:true,message:'请输入密码',trigger:'blur'}
    ],
    no:[
      {required:true,message:'请输入工号',trigger:'blur'}
    ],
    confirmPassword:[{
      validator:validatePass,trigger:'blur'
    }]
  }
})
const formRef = ref()


const register =() =>{
  formRef.value.validate((valid) =>{
    if(valid){
      request.post('/register',data.form).then(res =>{
        if(res.code ==="200"){ //注册成功
          //注册接口只返回操作结果，不返回用户数据，这里不要写缓存，否则会存成 "undefined"
          ElMessage.success('注册成功')
          setTimeout(()=>{
            location.href='/Login'
          },500)

        }
        else{
          ElMessage.error(res.msg)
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

