<!--
  文章广场：所有已发布的文章，管理员和员工都能浏览。
  点开才会进详情页，详情页负责 +1 阅读量 —— 列表本身不计数，避免刷列表把 PV 刷上去。
-->
<template>
  <div class="card" style="margin-bottom: 5px">
    <el-input style="width: 240px;margin-right: 5px" v-model="data.title" placeholder="请输入标题搜索"
              :prefix-icon="Search" clearable @clear="clearTitle" @keyup.enter="search"/>
    <el-button type="primary" @click="search">查询</el-button>
    <el-button type="warning" @click="reset">重置</el-button>
  </div>

  <div v-loading="data.loading">
    <div v-if="!data.list.length && !data.loading" class="card empty">暂无已发布的文章</div>

    <div class="post-grid">
      <div v-for="post in data.list" :key="post.id" class="card post" @click="open(post.id)">
        <el-image v-if="post.img" :src="post.img" class="cover" fit="cover"/>
        <div v-else class="cover cover-empty">暂无封面</div>
        <div class="post-main">
          <div class="post-title">{{ post.title }}</div>
          <div class="post-desc">{{ post.description || '暂无简介' }}</div>
          <div class="post-foot">
            <span>{{ post.authorName || '—' }}</span>
            <span>·</span>
            <span>{{ post.time }}</span>
            <span class="pv">
              <el-icon><View/></el-icon>
              {{ post.pv || 0 }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>

  <div class="card" v-if="data.total > 0" style="margin-top: 5px">
    <el-pagination
        @size-change="load"
        @current-change="load"
        v-model:current-page="data.pageNum"
        v-model:page-size="data.pageSize"
        :page-sizes="[6,9,12]"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="data.total"
    />
  </div>
</template>

<script setup>
import {reactive} from "vue";
import {useRouter} from "vue-router";
import {Search, View} from "@element-plus/icons-vue";
import request from "@/utils/request.js";

const router = useRouter()

const data = reactive({
  title: null,
  list: [],
  pageNum: 1,
  pageSize: 6,
  total: 0,
  loading: false
})

const load = () => {
  data.loading = true
  request.get('/post/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      title: data.title || null
    }
  }).then(res => {
    data.list = res.data.list || []
    data.total = res.data.total
  }).finally(() => {
    data.loading = false
  })
}
load()

const search = () => {
  data.pageNum = 1
  load()
}

// clearable 的叉只清 v-model，不触发回车，单独监听
const clearTitle = () => {
  data.title = null
  data.pageNum = 1
  load()
}

const reset = () => {
  data.title = null
  data.pageNum = 1
  load()
}

const open = (id) => router.push('/manage/post/' + id)
</script>

<style scoped>
.post-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 10px;
}

.post {
  display: flex;
  gap: 12px;
  padding: 12px;
  cursor: pointer;
  transition: box-shadow .2s, transform .2s;
}

.post:hover {
  box-shadow: 0 2px 14px rgba(0, 0, 0, .12);
  transform: translateY(-1px);
}

.post:hover .post-title {
  color: #1fb698;
}

.cover {
  width: 100px;
  height: 76px;
  border-radius: 6px;
  flex-shrink: 0;
}

.cover-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  font-size: 12px;
  color: #c0c4cc;
}

.post-main {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.post-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color .2s;
}

.post-desc {
  margin-top: 6px;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.post-foot {
  margin-top: auto;
  padding-top: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #a8abb2;
}

.pv {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.empty {
  padding: 40px;
  text-align: center;
  font-size: 13px;
  color: #a8abb2;
}
</style>
