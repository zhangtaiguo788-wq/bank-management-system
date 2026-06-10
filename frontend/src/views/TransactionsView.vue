<template>
  <div>
    <h1 class="page-title">存款取款</h1>
    <div class="filter-card">
      <el-form :model="form" label-width="90px" style="max-width: 520px">
        <el-form-item label="账户号"><el-input v-model="form.accountNo" /></el-form-item>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0.01" :precision="2" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleDeposit">存款</el-button>
          <el-button type="warning" @click="handleWithdraw">取款</el-button>
          <el-button @click="loadRecords">查询流水</el-button>
        </el-form-item>
      </el-form>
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
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deposit, getTransactions, withdraw } from '../api/bank'

const form = reactive({ accountNo: '100000000001', amount: 100, remark: '' })
const records = ref([])

const handleDeposit = async () => {
  await deposit(form)
  ElMessage.success('存款成功')
  await loadRecords()
}

const handleWithdraw = async () => {
  await withdraw(form)
  ElMessage.success('取款成功')
  await loadRecords()
}

const loadRecords = async () => {
  records.value = await getTransactions(form.accountNo)
}

const money = (value) => Number(value || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
const typeText = (type) => ({ DEPOSIT: '存款', WITHDRAW: '取款', LOAN: '贷款', REPAYMENT: '还款' }[type] || type)
const typeTag = (type) => ({ DEPOSIT: 'success', WITHDRAW: 'warning', LOAN: 'primary', REPAYMENT: 'info' }[type] || 'info')
</script>
