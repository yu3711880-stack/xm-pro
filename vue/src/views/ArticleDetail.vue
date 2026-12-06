<!--
  文章详情（管理员 / 员工都能看）
  数据来自 GET /post/detail/{id}：只返回已发布的文章，同时给这篇文章 +1 阅读量。
  从首页「最新文章」「本周热文」和文章广场点进来。
-->
<template>
  <div class="card detail" v-loading="data.loading">
    <div class="detail-bar">
      <el-button link type="primary" @click="goBack">
        <el-icon><ArrowLeft/></el-icon>
        返回
      </el-button>
      <span class="pv">
        <el-icon><View/></el-icon>
        {{ data.article.pv || 0 }} 次阅读
      </span>
    </div>

    <template v-if="data.article.id">
      <h1 class="title">{{ data.article.title }}</h1>
      <div class="meta">
        <span>作者：{{ data.article.authorName || '—' }}</span>
        <span>发布于 {{ data.article.time || '尚未发布' }}</span>
      </div>
      <el-image v-if="data.article.img" :src="data.article.img" class="cover" fit="cover"/>
      <div v-if="data.article.description" class="desc">{{ data.article.description }}</div>
      <div class="editor-content-view" v-html="data.article.content"></div>
    </template>

    <el-empty v-else-if="!data.loading" description="文章不存在或尚未发布"/>
  </div>
</template>

<script setup>
import {onMounted, reactive} from "vue";
import {useRoute, useRouter} from "vue-router";
import {ArrowLeft, View} from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import '@/assets/view.css'

const route = useRoute()
const router = useRouter()

const data = reactive({
  article: {},
  loading: true
})

const load = () => {
  data.loading = true
  request.get('/post/detail/' + route.params.id).then(res => {
    if (res.code === '200') {
      data.article = res.data || {}
    } else {
      ElMessage.error(res.msg || '文章不存在或尚未发布')
    }
  }).finally(() => {
    data.loading = false
  })
}

// 从哪来回哪去；直接刷进来的（没有上一页）就回文章广场
const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/manage/postList')
  }
}

onMounted(load)
</script>

<style scoped>
.detail {
  padding: 16px 24px 30px;
}

.detail-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 10px;
  border-bottom: 1px solid #f2f2f2;
}

.pv {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.title {
  margin: 18px 0 10px;
  font-size: 24px;
  line-height: 1.4;
  color: #303133;
  text-align: center;
}

.meta {
  display: flex;
  justify-content: center;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

.cover {
  display: block;
  max-width: 100%;
  max-height: 360px;
  margin: 18px auto 0;
  border-radius: 6px;
}

.desc {
  margin: 18px 0 0;
  padding: 10px 14px;
  border-left: 3px solid #1fb698;
  background: #f6fffc;
  font-size: 13px;
  color: #606266;
  line-height: 1.7;
}
</style>
