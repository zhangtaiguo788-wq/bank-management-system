<template>
  <div>
    <h1 class="page-title">操作日志</h1>
    <div class="filter-card">
      <div class="toolbar">
        <el-input v-model="query.module" placeholder="模块" style="width: 180px" clearable />
        <el-input v-model="query.username" placeholder="用户名" style="width: 180px" clearable />
        <el-button type="primary" @click="load">查询</el-button>
      </div>
    </div>
    <el-table :data="logs" border stripe size="large" class="table-card">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户" />
      <el-table-column prop="module" label="模块" />
      <el-table-column prop="operation" label="操作" />
      <el-table-column prop="requestMethod" label="请求方式" />
      <el-table-column prop="requestUri" label="请求地址" min-width="180" />
      <el-table-column prop="result" label="结果">
        <template #default="{ row }">
          <el-tag :type="row.result === 'SUCCESS' ? 'success' : 'danger'" effect="plain" class="modern-tag">{{ row.result === 'SUCCESS' ? '成功' : '失败' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="costTime" label="耗时ms" />
      <el-table-column prop="createTime" label="时间" min-width="190" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getOperationLogs } from '../api/bank'

const query = reactive({ module: '', username: '' })
const logs = ref([])

const load = async () => {
  logs.value = await getOperationLogs(query)
}

onMounted(load)
</script>
