<template>
  <div>
    <h1 class="page-title">交易流水</h1>
    <div class="filter-card">
      <div class="toolbar">
        <el-input v-model="accountNo" placeholder="账户号" style="width: 220px" />
        <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="download">导出Excel</el-button>
      </div>
    </div>
    <el-table :data="records" border stripe size="large" class="table-card">
      <el-table-column prop="id" label="流水ID" width="90" />
      <el-table-column prop="transactionNo" label="流水号" min-width="220" />
      <el-table-column prop="transactionType" label="类型">
        <template #default="{ row }">
          <el-tag :type="typeTag(row.transactionType)" effect="plain" class="modern-tag">{{ typeText(row.transactionType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额">
        <template #default="{ row }">
          <span :class="row.transactionType === 'DEPOSIT' || row.transactionType === 'LOAN' ? 'amount-plus' : 'amount-minus'">
            {{ row.transactionType === 'DEPOSIT' || row.transactionType === 'LOAN' ? '+' : '-' }} ￥{{ money(row.amount) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="beforeBalance" label="交易前余额">
        <template #default="{ row }"><span class="amount-normal">￥{{ money(row.beforeBalance) }}</span></template>
      </el-table-column>
      <el-table-column prop="balanceAfter" label="交易后余额">
        <template #default="{ row }"><span class="amount-normal">￥{{ money(row.balanceAfter) }}</span></template>
      </el-table-column>
      <el-table-column prop="transactionTime" label="交易时间" min-width="190" />
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { exportTransactions, getTransactions } from '../api/bank'

const accountNo = ref('100000000001')
const dateRange = ref([])
const records = ref([])

const load = async () => {
  if (!accountNo.value) {
    ElMessage.warning('请输入账户号')
    return
  }
  records.value = await getTransactions(accountNo.value)
}

const download = async () => {
  const response = await exportTransactions({
    accountNo: accountNo.value || undefined,
    startDate: dateRange.value?.[0],
    endDate: dateRange.value?.[1]
  })
  const blob = new Blob([response.data], {
    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
  })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '交易流水.xlsx'
  link.click()
  URL.revokeObjectURL(url)
}

const money = (value) => Number(value || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
const typeText = (type) => ({ DEPOSIT: '存款', WITHDRAW: '取款', LOAN: '贷款', REPAYMENT: '还款' }[type] || type)
const typeTag = (type) => ({ DEPOSIT: 'success', WITHDRAW: 'warning', LOAN: 'primary', REPAYMENT: 'info' }[type] || 'info')
</script>
