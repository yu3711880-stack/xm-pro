<template>
  <div class="card" style="margin-bottom: 5px">
    <el-input style="width: 240px;margin-right: 5px " v-model="data.name" placeholder="请输入内容搜索" prefix-icon="Search"/>
    <el-button type="primary" @click="load">查询</el-button>
    <el-button type="warning" @click="reset">重置</el-button>
  </div>

  <div class="card" style="margin-bottom: 5px">
    <el-button type="primary" @click="handleAdd">新增</el-button>
    <el-button type="danger" @click="delBatch">批量删除</el-button>
    <el-upload style="display: inline-block;margin: 0 10px "
        action="#"
        accept=".xlsx,.xls"
        :show-file-list="false"
        :http-request="importRequest"
    >
    <el-button type="info">导入</el-button>
    </el-upload>
    <el-button type="success" :loading="exporting" @click="exportData">导出</el-button>
  </div>

  <div class="card" style="margin-bottom: 5px">
    <el-table :data="data.tabledata" @selection-change="handleSelectionChange" style="width: 100%" stripe>
      <el-table-column type="selection"  width="55" />
      <el-table-column label="账号" prop="username" />
      <el-table-column label="图像">
      <template #default="scope">
        <img v-if="scope.row.avatar" :src="scope.row.avatar" alt="" style="display: block;width:40px;height:30px;border-radius: 50%"></img>
      </template>
      </el-table-column>
      <el-table-column label="名称" prop="name" />
      <el-table-column label="性别" prop="sex" />
      <el-table-column label="工号" prop="no" />
      <el-table-column label="年龄" prop="age" />
      <el-table-column label="个人介绍" prop="descr" show-overflow-tooltip/>
      <el-table-column label="部门" prop="departmentName" />
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button @click="handleUpdate(scope.row)" type="primary" :icon="Edit" circle></el-button>
          <el-button @click="del(scope.row.id)" type="danger" :icon="Delete" circle></el-button>
        </template>
      </el-table-column>


    </el-table>
    <div style="margin-top: 10px">
      <el-pagination
          @size-change="load"
          @current-change="load"
          v-model:current-page="data.pageNum"
          v-model:page-size="data.pageSize"
          :page-sizes="[3,6,9]"
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="data.total"
      />
    </div>

    <el-dialog title="员工信息"  v-model="data.formVisible" width="500" destroy-on-close>
      <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style = "padding-right:50px;padding-top: 20px ">

        <el-form-item label="账号" prop="username">
          <el-input :disabled="!!data.form.id" v-model="data.form.username" autocomplete="off" placeholder="请输入账号"/>
        </el-form-item>

        <el-form-item label="部门">
          <el-select style="width:100%" v-model="data.form.departmentId">
            <el-option v-for="item in data.departmentList" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="头像" >
          <el-upload
              action="http://localhost:9090/files/upload"
              :headers="uploadHeaders"
              list-type="picture"
              :on-success="handleAvatarSuccess"
          >
            <el-button type="primary">
              上传图像
            </el-button>

          </el-upload>
        </el-form-item>


        <el-form-item label="名称" prop="name">
          <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入名称"/>
        </el-form-item>

        <el-form-item label="性别" >
         <el-radio-group v-model="data.form.sex">
           <el-radio value="男" label="男"></el-radio>
           <el-radio value="女" label="女"></el-radio>
         </el-radio-group>
        </el-form-item>

        <el-form-item label="工号" prop="no">
          <el-input v-model="data.form.no" autocomplete="off" placeholder="请输入工号"></el-input>
        </el-form-item>

        <el-form-item label="年龄">
          <el-input-number  style=width:180px :min="18" v-model="data.form.age" autocomplete="off" placeholder="请输入年龄"></el-input-number>
        </el-form-item>

        <el-form-item label="个人介绍">
          <el-input type="textarea" v-model="data.form.descr" autocomplete="off" placeholder="请输入个人介绍"></el-input>
        </el-form-item>

      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" @click="save">保存</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import {reactive,ref} from "vue";
import {Edit,Search,Delete} from "@element-plus/icons-vue";
import request from '@/utils/request'
import {ElMessage, ElMessageBox} from "element-plus";

// el-upload 自己发的 XHR 不走 axios 拦截器，需要手动带上 Token
const uploadHeaders = {Authorization: 'Bearer ' + (localStorage.getItem('xm-pro-token') || '')}

const data = reactive({
  name:null
  ,
  tabledata:[

  ],
  pageNum:1,
  pageSize:8,
  total:0,
  formVisible:false,
  form:{},
  ids:[],
  departmentList:[],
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

const formRef = ref()

  request.get("/department/selectAll").then(res =>{
    data.departmentList = res.data
  })

const exporting = ref(false)

// 导出：原来是 window.open，浏览器没法带 Authorization 头，后端直接 401。
// 改成走 axios 拿二进制流，手动生成本地链接触发下载，令牌由请求拦截器统一注入。
const exportData = async () => {
  exporting.value = true
  try {
    const blob = await request.get('/employee/export', {responseType: 'blob'})
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `员工信息_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(link)
    link.click()
    link.remove()
    // 立刻 revoke 在部分浏览器会让下载失败，延迟释放
    setTimeout(() => URL.revokeObjectURL(url), 1000)
    ElMessage.success('导出成功')
  } catch (e) {
    // 401/403/500 的提示由 request.js 的响应拦截器统一给出
  } finally {
    exporting.value = false
  }
}

// 导入：el-upload 自己发的请求拿不到后端返回的 msg（500 只会给一句“上传失败”），
// 改用自定义上传走 axios，校验失败的「第几行什么问题」才能显示出来。
const importRequest = async (options) => {
  const form = new FormData()
  form.append('file', options.file)
  try {
    const res = await request.post('/employee/import', form)
    if (res.code === '200') {
      ElMessage.success(`导入成功，共 ${res.data ?? 0} 条`)
      data.pageNum = 1
      data.name = null
      load()
      options.onSuccess(res)
    } else {
      ElMessage.error(res.msg || '导入失败')
      options.onError(new Error(res.msg || '导入失败'))
    }
  } catch (e) {
    options.onError(e)
  }
}
const load = () =>{
  request.get('/employee/selectPage',{ //?pageNum=1&pageSize=8
    params:{
      pageNum:data.pageNum,
      pageSize:data.pageSize,
      name:data.name
    }
      }
  ).then(res =>{
    data.tabledata = res.data.list || []
    data.total = res.data.total

  })
}
load()
const reset = () => {
  data.name = null
  load()
}

const handleAdd =() => {
  data.formVisible = true
  data.form ={}
}

const save =() => { //在save里面做两种操作，一个是新增，一个是编辑
  formRef.value.validate((valid) =>{
    if(valid){
      data.form.id ? update() : add()

    }
  })

}

const add =() =>{
  request.post('/employee/add',data.form).then(res =>{ //新增的对象里面没有id
    if(res.code == '200') {
      data.formVisible=false
      ElMessage.success("操作成功")

      load() //新增后一定要加载最新的数据
    }else{
      ElMessage.error(res.msg)

    }
  })
}

const update =() =>{
  request.put('/employee/update',data.form).then(res =>{//更新的对象里面包含id
    if(res.code == '200') {
      data.formVisible=false
      ElMessage.success("操作成功")

      load() //更新后一定要加载最新的数据
    }else{
      ElMessage.error(res.msg)

    }
  })
}

const handleUpdate =(row) => {
  data.form = JSON.parse(JSON.stringify(row)) //深拷贝一个新的对象用于编辑这样就不会影响行对象
  data.formVisible=true
}
const handleAvatarSuccess =(res)  =>{
  data.form.avatar = res.data
}

const del =(id) => {
  ElMessageBox.confirm('删除数据后无法恢复，您确认删除吗','删除确认',{type:'warning'}).then(()=>{
  request.delete('employee/delete/' +id).then(res => {
    if (res.code == '200') {
      ElMessage.success("操作成功")
      load() //删除后一定要加载最新的数据
    } else {
      ElMessage.error(res.msg)

    }
  })
      }).catch()

}

const handleSelectionChange =(rows) =>{ //返回所有选中的行对象数组
  console.log(rows)
  //从选中的行数组里面取出所有行的id组成一个新的数组
  data.ids=rows.map(row => row.id)
  console.log(data.ids)

}

const delBatch =() =>{
  if(data.ids.length === 0){
    ElMessage.warning("请选择数据")
    return
  }
  ElMessageBox.confirm('删除数据后无法恢复，您确认删除吗','删除确认',{type:'warning'}).then(()=> {

    request.delete('/employee/deleteBatch', {data: data.ids}).then(res => {
      if (res.code == 200) {
        ElMessage.success("操作成功")
        load()
      } else {
        ElMessage.error(res.msg)


      }

    })
  }).catch()
}
</script>