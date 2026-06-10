<template>
  <div>
    <h1 class="page-title">账户管理</h1>
    <div class="filter-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="账户号"><el-input v-model="query.accountNo" clearable /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="query.accountName" clearable /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
            <el-option label="冻结" :value="0" />
            <el-option label="注销" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="openCreate">新增账户</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="accounts" border stripe size="large" class="table-card">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="accountNo" label="账户号" min-width="150" />
      <el-table-column prop="accountName" label="姓名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="accountType" label="类型">
        <template #default="{ row }">
          <span class="account-type-pill">{{ accountTypeText(row.accountType) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="balance" label="余额">
        <template #default="{ row }"><span class="amount-normal">￥{{ money(row.balance) }}</span></template>
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" effect="plain" class="modern-tag">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="openDate" label="开户日期" />
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">修改</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '修改账户' : '新增账户'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
        <el-form-item label="账户号"><el-input v-model="form.accountNo" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.accountName" /></el-form-item>
        <el-form-item label="身份证号"><el-input v-model="form.idCard" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="账户类型">
          <el-select v-model="form.accountType" style="width: 180px">
            <el-option label="储蓄账户" value="SAVINGS" />
            <el-option label="信用账户" value="CREDIT" />
          </el-select>
        </el-form-item>
        <el-form-item label="初始余额"><el-input-number v-model="form.balance" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="状态"><el-input-number v-model="form.status" :min="0" :max="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createAccount, deleteAccount, getAccounts, updateAccount } from '../api/bank'

const query = reactive({ accountNo: '', accountName: '', status: undefined })
const accounts = ref([])
const dialogVisible = ref(false)
const form = reactive({})

const resetForm = () => {
  Object.assign(form, {
    id: undefined,
    userId: 1,
    accountNo: '',
    accountName: '',
    idCard: '',
    phone: '',
    accountType: 'SAVINGS',
    balance: 0,
    status: 1
  })
}

const load = async () => {
  accounts.value = await getAccounts(query)
}

const money = (value) => Number(value || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
const statusText = (status) => ({ 0: '冻结', 1: '正常', 2: '注销' }[status] || '未知')
const statusType = (status) => ({ 0: 'warning', 1: 'success', 2: 'danger' }[status] || 'info')
const accountTypeText = (type) => ({ SAVINGS: '储蓄账户', CREDIT: '信用账户' }[type] || type)

const openCreate = () => {
  resetForm()
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const save = async () => {
  if (form.id) {
    await updateAccount(form.id, form)
  } else {
    await createAccount(form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  await load()
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确认删除账户 ${row.accountNo}？`, '提示', { type: 'warning' })
  await deleteAccount(row.id)
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<style scoped>
.account-type-pill {
  display: inline-flex;
  align-items: center;
  height: 28px;
  padding: 0 12px;
  border: 1px solid rgba(59, 130, 246, .34);
  border-radius: 999px;
  color: #bfdbfe;
  background: rgba(59, 130, 246, .10);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: .2px;
  transition: transform .16s ease, border-color .16s ease, box-shadow .16s ease;
}

.account-type-pill:hover {
  transform: translateY(-1px);
  border-color: rgba(96, 165, 250, .72);
  box-shadow: 0 0 16px rgba(59, 130, 246, .16);
}
</style>
