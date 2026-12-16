<!-- 员工投稿：只能看/改自己的文章，提交后进入待审核 -->
<template>
  <div class="card" style="margin-bottom: 5px">
    <el-input style="width: 240px;margin-right: 5px" v-model="data.title" placeholder="请输入标题搜索"
              :prefix-icon="Search" clearable @clear="clearTitle" @keyup.enter="search"/>
    <el-select v-model="data.status" placeholder="全部状态" clearable style="width: 130px;margin-right: 5px">
      <el-option label="待审核" :value="0"/>
      <el-option label="已通过" :value="1"/>
      <el-option label="已驳回" :value="2"/>
    </el-select>
    <el-button type="primary" @click="load">查询</el-button>
    <el-button type="warning" @click="reset">重置</el-button>
  </div>

  <div class="card" style="margin-bottom: 5px">
    <el-button type="primary" @click="handleAdd">写文章投稿</el-button>
    <span style="margin-left: 12px;color:#909399;font-size:13px">投稿后需管理员审核，通过后才会发布</span>
  </div>

  <div class="card" style="margin-bottom: 5px">
    <el-table :data="data.tabledata" style="width: 100%" stripe>
      <el-table-column label="标题" prop="title" min-width="200" show-overflow-tooltip/>
      <el-table-column label="封面" width="80">
        <template #default="scope">
          <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported
                    style="display: block;width:40px;height:30px"/>
          <span v-else style="color:#c0c4cc">—</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="tagType(scope.row.status)">{{ tagText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审核意见" min-width="180" show-overflow-tooltip>
        <template #default="scope">
          <span v-if="scope.row.status === 2" style="color:#f56c6c">{{ scope.row.reason || '（管理员未填写原因）' }}</span>
          <span v-else style="color:#c0c4cc">—</span>
        </template>
      </el-table-column>
      <el-table-column label="投稿时间" width="170">
        <template #default="scope">{{ scope.row.createTime || '—' }}</template>
      </el-table-column>
      <el-table-column label="阅读量" width="90">
        <template #default="scope">
          <span :style="{color: scope.row.status === 1 ? '#1fb698' : '#c0c4cc'}">
            {{ scope.row.status === 1 ? (scope.row.pv || 0) : '—' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="190">
        <template #default="scope">
          <el-button type="primary" link @click="view(scope.row)">查看</el-button>
          <el-button type="primary" link :disabled="scope.row.status === 1" @click="handleUpdate(scope.row)">编辑</el-button>
          <el-button type="danger" link :disabled="scope.row.status === 1" @click="del(scope.row.id)">删除</el-button>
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
  </div>

  <!-- 编辑 / 投稿弹窗 -->
  <el-dialog :title="data.form.id ? '修改文章' : '写文章投稿'" v-model="data.formVisible" width="50%" destroy-on-close>
    <el-form ref="formRef" :model="data.form" :rules="rules" label-width="80px" style="padding-right:50px;padding-top: 20px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="data.form.title" autocomplete="off" placeholder="请输入标题"
                  maxlength="100" show-word-limit/>
      </el-form-item>
      <el-form-item label="封面" prop="img">
        <el-upload
            action="http://localhost:9090/files/upload"
            :headers="uploadHeaders"
            list-type="picture"
            :on-success="handleImgSuccess"
        >
          <el-button type="primary">上传封面</el-button>
        </el-upload>
      </el-form-item>
      <el-form-item label="简介" prop="description">
        <el-input type="textarea" :rows="3" v-model="data.form.description" autocomplete="off"
                  placeholder="请输入简介（最多 200 字）" maxlength="200" show-word-limit/>
      </el-form-item>
      <el-form-item label="内容" prop="content">
        <div style="border:1px solid #ccc;width:100%">
          <Toolbar style="border-bottom: 1px solid #ccc" :editor="editorRef" :mode="mode"/>
          <Editor
              style="height: 400px;overflow-y:hidden"
              v-model="data.form.content"
              :mode="mode"
              :defaultConfig="editorConfig"
              @onCreated="handleCreated"
          />
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="save">
          {{ data.form.id ? '保存并重新提交' : '提交审核' }}
        </el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 查看内容 -->
  <el-dialog title="内容" v-model="data.viewVisible" width="50%" :close-on-click-modal="false">
    <div class="editor-content-view" style="padding:20px" v-html="data.content"></div>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.viewVisible = false">关 闭</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import {onBeforeUnmount, reactive, ref, shallowRef} from "vue";
import {useRouter} from "vue-router";
import {Search} from "@element-plus/icons-vue";
import request from '@/utils/request'
import {ElMessage, ElMessageBox} from "element-plus";
import '@wangeditor/editor/dist/css/style.css'
import {Editor, Toolbar} from '@wangeditor/editor-for-vue'
import '@/assets/view.css'

const router = useRouter()

// el-upload / wangEditor 自己发的 XHR 不走 axios 拦截器，需要手动带上 Token
const uploadHeaders = {Authorization: 'Bearer ' + (localStorage.getItem('xm-pro-token') || '')}

const formRef = ref()
const submitting = ref(false)

// 与后端 ArticleService.validateAndClean 保持同一套规则：前端先提示，后端仍然会再校验一遍
const plainText = (html) => (html || '')
    .replace(/<[^>]*>/g, '')
    .replace(/&nbsp;/gi, ' ')
    .replace(/\s+/g, '')

const rules = {
  title: [{
    validator: (rule, value, callback) => {
      const v = (value || '').trim()
      if (!v) return callback(new Error('请填写标题'))
      if (v.length < 2) return callback(new Error('标题至少 2 个字'))
      if (v.length > 100) return callback(new Error('标题不能超过 100 个字'))
      callback()
    },
    trigger: 'blur'
  }],
  img: [{
    validator: (rule, value, callback) => {
      if (value && !/^https?:\/\//.test(value)) {
        return callback(new Error('封面地址格式不正确，请重新上传'))
      }
      callback()
    },
    trigger: 'change'
  }],
  description: [{
    validator: (rule, value, callback) => {
      const v = (value || '').trim()
      if (!v) return callback(new Error('请填写简介'))
      if (v.length > 200) return callback(new Error('简介不能超过 200 个字'))
      callback()
    },
    trigger: 'blur'
  }],
  content: [{
    validator: (rule, value, callback) => {
      if (!value) return callback(new Error('请填写内容'))
      if (value.length > 50000) return callback(new Error('正文内容过长，请精简后再提交'))
      if (plainText(value).length < 20) return callback(new Error('正文至少需要 20 个字'))
      callback()
    },
    trigger: 'change'
  }]
}

const data = reactive({
  title: null,
  status: null,
  tabledata: [],
  pageNum: 1,
  pageSize: 8,
  total: 0,
  formVisible: false,
  form: {},
  viewVisible: false,
  content: null
})

/* wangEditor5 初始化开始 */
const baseUrl = "http://localhost:9090"
const editorRef = shallowRef()
const mode = 'default'
const editorConfig = {MENU_CONF: {}}
editorConfig.MENU_CONF['uploadImage'] = {
  server: baseUrl + '/files/wang/upload',
  fieldName: 'file',
  headers: uploadHeaders
}
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})
const handleCreated = (editor) => {
  editorRef.value = editor
}
/* wangEditor5 初始化结束 */

const tagText = (status) => ({0: '待审核', 1: '已通过', 2: '已驳回'}[status] || '未知')
const tagType = (status) => ({0: 'warning', 1: 'success', 2: 'danger'}[status] || 'info')

const load = () => {
  request.get('/myArticle/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      title: data.title || null,
      status: data.status === '' ? null : data.status
    }
  }).then(res => {
    data.tabledata = res.data.list || []
    data.total = res.data.total
  })
}
load()

const reset = () => {
  data.title = null
  data.status = null
  data.pageNum = 1
  load()
}

// 回车搜索：条件变了，页码回第一页
const search = () => {
  data.pageNum = 1
  load()
}

// clearable 的叉只清 v-model、不触发 keyup.enter，要单独监听 clear
const clearTitle = () => {
  data.title = null
  data.pageNum = 1
  load()
}

const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

// 编辑前先拉一次详情，避免列表里的旧内容覆盖别人（或管理员审核后）的改动
const handleUpdate = (row) => {
  request.get('/myArticle/selectById/' + row.id).then(res => {
    if (res.code !== '200') {
      ElMessage.error(res.msg || '文章不存在')
      load()
      return
    }
    data.form = res.data
    data.formVisible = true
  })
}

const save = () => {
  if (submitting.value || !formRef.value) return
  formRef.value.validate((valid) => {
    if (!valid) return
    data.form.id ? update() : add()
  })
}

const add = () => {
  submitting.value = true
  request.post('/myArticle/add', data.form).then(res => {
    if (res.code == '200') {
      data.formVisible = false
      if (res.data) {
        // 检测到联系方式/外链：投稿已成功，但提醒作者确认
        ElMessage.warning({message: '已提交，等待管理员审核。' + res.data, duration: 6000, showClose: true})
      } else {
        ElMessage.success('已提交，等待管理员审核')
      }
      data.pageNum = 1
      load()
    } else {
      ElMessage.error(res.msg)
    }
  }).finally(() => {
    submitting.value = false
  })
}

const update = () => {
  submitting.value = true
  request.put('/myArticle/update', data.form).then(res => {
    if (res.code == '200') {
      data.formVisible = false
      if (res.data) {
        ElMessage.warning({message: '已重新提交，等待管理员审核。' + res.data, duration: 6000, showClose: true})
      } else {
        ElMessage.success('已重新提交，等待管理员审核')
      }
      load()
    } else {
      ElMessage.error(res.msg)
    }
  }).finally(() => {
    submitting.value = false
  })
}

const handleImgSuccess = (res) => {
  data.form.img = res.data
}

const view = (row) => {
  // 已发布的去详情页看（能看到实时阅读量）；没通过的还是弹窗，草稿不该走公开阅读接口
  if (row.status === 1) {
    router.push('/manage/post/' + row.id)
    return
  }
  data.content = row.content
  data.viewVisible = true
}

const del = (id) => {
  ElMessageBox.confirm('删除后无法恢复，确认删除这篇文章吗', '删除确认', {type: 'warning'}).then(() => {
    request.delete('/myArticle/delete/' + id).then(res => {
      if (res.code == '200') {
        ElMessage.success('操作成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  })
}
</script>
