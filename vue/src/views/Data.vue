
<template>
<div>
  <div style="display: flex;grid-gap: 10px">
 <div class="card" style="padding: 20px;flex: 1;height: 400px" id="bar"></div>
  <div class="card" style="padding: 20px;flex: 1;height: 400px" id="line"></div>
  </div>
</div>




</template>

<script setup>
import {reactive,onMounted} from "vue";
import * as echarts from 'echarts';
import request from "@/utils/request.js";
const barOption = {
  title: {
    text: '各部门员工数量'
  },
  tooltip: {},
  legend: {
    data: ['人数']
  },
  xAxis: {
    data: []
  },
  yAxis: {},
  series: [
    {
      name: '人数',
      type: 'bar',
      data: [],
      itemStyle:{
        normal:{
          color:function(params){
            let colors=['#dd6b66',
              '#8dc1a9',
              '#ea7e53',
              '#eedd78',
              '#73a373',
              '#73b9bc',
                      ]
            return colors[params.dataIndex % colors.length] //0 % 6 = 0 , 1 % 6 = 1
          }
        },
      },
    }
  ]
};

const lineOption = {
  title: {
    text: '近七天发布的文章数量'
  },
  tooltip: {},
  legend: {
    trigger:'item'
  },
  xAxis: {
    data: []
  },
  yAxis: {},
  series: [
    {
      name: '发布文章数',
      type: 'line',
      data: [],
      smooth:true
    }
  ]
};



const data = reactive({


})
//onMounted 表示页面所有的dom元素初始化完成了
onMounted(() =>{
  //基于准备好的dom,初始化echarts实例
  const barChart = echarts.init(document.getElementById('bar'))

  request.get('/barData').then(res =>{
    barOption.xAxis.data = res.data.department;
    barOption.series[0].data = res.data.count;
    //使用钢指定好的配置项和数据显示图表
    barChart.setOption(barOption);
  })
  const lineChart = echarts.init(document.getElementById('line'))

  request.get('/lineData').then(res =>{
    lineOption.xAxis.data = res.data.date
    lineOption.series[0].data = res.data.count
    lineChart.setOption(lineOption);
  })




})





</script>



<style scoped>


</style>