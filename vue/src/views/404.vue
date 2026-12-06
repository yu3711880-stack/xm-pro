<template>
  <div style="text-align: center; margin-bottom: 10px" >
    <img src="@/assets/404.png" alt="">
  </div>
  <div>
    <el-button type="primary" style="width: 100px;height: 50px;margin: 0 auto;display: block" @click="goHome" >返回首页</el-button>
  </div>
</template>
<script setup>
const goHome =() =>{
  location.href="/manage/home"
}
</script>
<style scoped>
</style>