<!--
  文章管理（管理员专用）
  管理员在这里只做两件事：查看内容 + 审核（通过 / 驳回）。
  没有新增、编辑、删除入口 —— 文章由员工在「我的文章」里投稿产生。
-->
<template>
  <div class="card" style="margin-bottom: 5px">
    <el-input style="width: 240px;margin-right: 5px " v-model="data.title" placeholder="请输入标题搜索" :prefix-icon="Search" clearable @clear="clearTitle" @keyup.enter="search"/>
    <el-select v-model="data.status" placeholder="全部状态" clearable style="width: 130px;margin-right: 5px">
      <el-option label="待审核" :value="0"/>
      <el-option label="已通过" :value="1"/>
      <el-option label="已驳回" :value="2"/>
    </el-select>
    <el-button type="primary" @click="load">查询</el-button>
    <el-button type="warning" @click="reset">重置</el-button>
  </div>

  <div class="card" style="margin-bottom: 5px;display: flex;align-items: center">
    <el-tag v-if="data.pendingCount > 0" type="warning" style="cursor: pointer" @click="onlyPending">
      待审核 {{ data.pendingCount }} 篇，点击查看
    </el-tag>
    <span v-else style="color:#909399;font-size:13px">暂无待审核文章</span>
  </div>

  <div class="card" style="margin-bottom: 5px">
    <el-table :data="data.tabledata" style="width: 100%" stripe>
      <el-table-column label="标题" min-width="200" show-overflow-tooltip>
        <template #default="scope">
          <span>{{ scope.row.title }}</span>
          <el-tooltip v-if="scope.row.riskTip" :content="scope.row.riskTip" placement="top">
            <el-tag type="danger" effect="light" size="small" style="margin-left:6px">风险</el-tag>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="封面" width="70">
        <template #default="scope">
          <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" preview-teleported  style="display: block;width:40px;height:30px"></el-image>
          <span v-else style="color:#c0c4cc">—</span>
        </template>
      </el-table-column>
      <el-table-column label="作者" width="100">
        <template #default="scope">{{ scope.row.authorName || '—' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="95">
        <template #default="scope">
          <el-tag :type="tagType(scope.row.status)">{{ tagText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="简介" prop="description" min-width="120" show-overflow-tooltip/>
      <el-table-column label="投稿时间" width="165">
        <template #default="scope">{{ scope.row.createTime || '—' }}</template>
      </el-table-column>
      <el-table-column label="阅读量" width="90">
        <template #default="scope">
          <span :style="{color: scope.row.status === 1 ? '#1fb698' : '#c0c4cc'}">
            {{ scope.row.status === 1 ? (scope.row.pv || 0) : '—' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="审核意见" min-width="140" show-overflow-tooltip>
        <template #default="scope">
          <span v-if="scope.row.status === 2" style="color:#f56c6c">{{ scope.row.reason || '（未填写）' }}</span>
          <span v-else style="color:#c0c4cc">—</span>
        </template>
      </el-table-column>
      <el-table-column label="内容" width="80">
        <template #default="scope">
          <el-button type="primary" link @click="view(scope.row.content)">查看</el-button>
        </template>
      </el-table-column>
      <el-table-column label="审核" width="130">
        <template #default="scope">
          <el-button type="success" link :disabled="scope.row.status === 1" @click="approve(scope.row)">通过</el-button>
          <el-button type="danger" link :disabled="scope.row.status === 2" @click="reject(scope.row)">驳回</el-button>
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

    <el-dialog title="内容" v-model="data.viewVisible" width="50%" :close-on-click-modal="false">
      <div class="editor-content-view" style="padding:20px" v-html="data.content"></div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.viewVisible = false">关 闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {reactive} from "vue";
import {Search} from "@element-plus/icons-vue";
import {useRoute} from "vue-router";
import request from '@/utils/request'
import {ElMessage, ElMessageBox} from "element-plus";
import '@/assets/view.css'

const route = useRoute()

const data = reactive({
  title: null,
  // 首页/菜单带过来的 ?status=0 可以直接定位到待审核
  status: route.query.status === undefined ? null : Number(route.query.status),
  tabledata: [],
  pageNum: 1,
  pageSize: 8,
  total: 0,
  pendingCount: 0,
  viewVisible: false,
  content: null
})

const view = (content) => {
  data.content = content
  data.viewVisible = true
}

const tagText = (status) => ({0: '待审核', 1: '已通过', 2: '已驳回'}[status] || '未知')
const tagType = (status) => ({0: 'warning', 1: 'success', 2: 'danger'}[status] || 'info')

const load = () => {
  request.get('/article/selectPage', {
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
  request.get('/article/pendingCount').then(res => {
    data.pendingCount = res.data || 0
  })
}
load()

const reset = () => {
  data.title = null
  data.status = null
  data.pageNum = 1
  load()
}

// 回车搜索：标题条件变了，页码必须回第一页，否则可能停在一个不存在的页码上
const search = () => {
  data.pageNum = 1
  load()
}

// 点 clearable 的叉只会清空 v-model，不会触发 keyup.enter，所以单独监听 clear 事件
const clearTitle = () => {
  data.title = null
  data.pageNum = 1
  load()
}

// 顶部“待审核 N 篇”快捷入口
const onlyPending = () => {
  data.status = 0
  data.pageNum = 1
  load()
}

const approve = (row) => {
  ElMessageBox.confirm(`确认通过《${row.title}》吗？通过后立即发布，作者也能看到结果。`, '审核通过', {type: 'success'})
      .then(() => {
        request.put('/article/review', {id: row.id, status: 1}).then(res => {
          if (res.code == '200') {
            ElMessage.success('已通过')
            load()
          } else {
            ElMessage.error(res.msg)
          }
        })
      }).catch(() => {})
}

const reject = (row) => {
  ElMessageBox.prompt('请填写驳回原因，作者会在“我的文章”里看到这条意见', '驳回文章', {
    inputPlaceholder: '例如：内容不完整，请补充数据来源',
    inputValidator: (v) => (v && v.trim() ? true : '驳回原因不能为空'),
    type: 'warning'
  }).then(({value}) => {
    request.put('/article/review', {id: row.id, status: 2, reason: value.trim()}).then(res => {
      if (res.code == '200') {
        ElMessage.success('已驳回')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}
</script>
