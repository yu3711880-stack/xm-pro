<template>
  <div class="card" style="width: 50%">

    <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style = "padding-right:50px;padding-top: 20px ">
      <div style="width:100%;display: flex;justify-content: center;margin-bottom: 20px">

        <el-upload
            class="avatar-uploader"
            action="http://localhost:9090/files/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"

        >
          <img v-if="data.form.avatar" :src="data.form.avatar" class="avatar" />
          <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
        </el-upload>
      </div>

      <el-form-item label="账号" prop="username" >
        <el-input disabled v-model="data.form.username" autocomplete="off" placeholder="请输入账号"/>
      </el-form-item>

      <el-form-item label="名称" prop="name">
        <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入名称"/>
      </el-form-item>

      <div v-if="data.user.role==='EMP' ">

      <el-form-item label="性别" >
        <el-radio-group v-model="data.form.sex">
          <el-radio value="男" label="男"></el-radio>
          <el-radio value="女" label="女"></el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="工号" prop="no">
        <el-input disabled v-model="data.form.no" autocomplete="off" placeholder="请输入工号"></el-input>
      </el-form-item>

      <el-form-item label="年龄">
        <el-input-number  style=width:180px :min="18" v-model="data.form.age" autocomplete="off" placeholder="请输入年龄"></el-input-number>
      </el-form-item>

      <el-form-item label="个人介绍">
        <el-input type="textarea" v-model="data.form.descr" autocomplete="off" placeholder="请输入个人介绍"></el-input>
      </el-form-item>

      </div>

      <div style="text-align: center" >
        <el-button @click="updateUser" type="primary" style="padding: 20px 30px">
            更新个人信息
        </el-button>
      </div>


    </el-form>

  </div>

</template>


<script setup>
import {reactive,ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";


const formRef = ref()
const data = reactive({
  user:JSON.parse(localStorage.getItem('xm-pro-user') || '{}'),
  form:{},
  rules:{
    username:[
      {required: true,message:"请输入账号",trigger:'blur'}
    ],
    name:[
      {required: true,message:"请输入名称",trigger:'blur'}
    ],
    no:[
      {required: true,message:"请输入工号",trigger:'blur'}
    ]
  }
})

const emit = defineEmits(['updateUser'])

// el-upload 是自己发的 XHR，不会走 axios 拦截器，所以手动带上 Token
const uploadHeaders = {Authorization: 'Bearer ' + (localStorage.getItem('xm-pro-token') || '')}

// 个人信息统一走 /person 接口，后端从 Token 里取身份，前端不需要再传 id
request.get("/person/info").then(res =>{
  data.form = res.data || {}
})

const updateUser =() =>{
  request.put('/person/update',data.form).then(res =>{
    if(res.code === '200') {
      ElMessage.success("个人信息更新成功")
      //重新拉一次，确保 localStorage 里是最新数据，同时不会存下密码
      request.get('/person/info').then(r =>{
        localStorage.setItem('xm-pro-user',JSON.stringify(r.data))
        emit('updateUser')
      })
    }
    else{
      ElMessage.error(res.msg)
    }
  })
}
const handleAvatarSuccess =(res)  =>{
  data.form.avatar = res.data
}
</script>
<style scoped>
.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}
</style>
<style>
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 50%;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}
.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}
.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 128px;
  height: 128px;
  text-align: center;
}
</style>



