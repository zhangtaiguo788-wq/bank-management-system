<template>
  <div class="loan-workbench">
    <header class="loan-hero">
      <div>
        <div class="section-kicker">CREDIT RISK MATRIX</div>
        <h1 class="page-title">贷款授信审核</h1>
      </div>
      <el-button @click="load">刷新贷款池</el-button>
    </header>

    <section class="credit-grid">
      <div class="loan-panel application-panel">
        <div class="panel-title">申请信息</div>
        <el-form :model="form" label-position="top">
          <div class="form-grid">
            <el-form-item label="账户ID">
              <el-input-number v-model="form.accountId" :min="1" controls-position="right" />
            </el-form-item>
            <el-form-item label="贷款金额">
              <el-input-number v-model="form.loanAmount" :min="0.01" :precision="2" controls-position="right" />
            </el-form-item>
            <el-form-item label="年利率">
              <el-input-number v-model="form.interestRate" :min="0" :step="0.0001" :precision="4" controls-position="right" />
            </el-form-item>
            <el-form-item label="月收入">
              <el-input-number v-model="form.monthlyIncome" :min="1" :precision="2" controls-position="right" />
            </el-form-item>
            <el-form-item label="年龄">
              <el-input-number v-model="form.age" :min="18" :max="80" controls-position="right" />
            </el-form-item>
            <el-form-item label="工作年限">
              <el-input-number v-model="form.workYears" :min="0" :max="60" controls-position="right" />
            </el-form-item>
            <el-form-item label="历史贷款次数">
              <el-input-number v-model="form.historicalLoanCount" :min="0" controls-position="right" />
            </el-form-item>
            <el-form-item label="逾期次数">
              <el-input-number v-model="form.overdueCount" :min="0" controls-position="right" />
            </el-form-item>
          </div>
          <div class="action-row">
            <el-button @click="handleGenerateCredit">生成征信评分</el-button>
            <el-button type="primary" @click="handleApply">提交贷款申请</el-button>
          </div>
        </el-form>
      </div>

      <div class="loan-panel assessment-panel">
        <div class="panel-title">征信评估</div>
        <div class="score-orbit" :class="`level-${creditLevel}`">
          <span>{{ creditScore }}</span>
          <small>信用分</small>
        </div>
        <div class="assessment-strip">
          <div>
            <span>信用等级</span>
            <strong>{{ levelText(creditLevel) }}</strong>
          </div>
          <div>
            <span>最大额度</span>
            <strong>￥{{ money(maxLoanAmount) }}</strong>
          </div>
          <div>
            <span>负债率</span>
            <strong>{{ ratioText(debtRatio) }}</strong>
          </div>
        </div>
        <div v-if="lastAudit.auditResult" class="audit-result" :class="lastAudit.auditResult.toLowerCase()">
          <span>{{ auditStatusText(lastAudit.auditResult) }}</span>
          <strong>{{ lastAudit.auditReason }}</strong>
        </div>
      </div>
    </section>

    <div class="table-toolbar">
      <el-select v-model="filters.auditStatus" clearable placeholder="审批状态" style="width: 180px" @change="load">
        <el-option label="通过" value="APPROVED" />
        <el-option label="拒绝" value="REJECTED" />
        <el-option label="待人工审核" value="PENDING_REVIEW" />
      </el-select>
      <el-select v-model="filters.repayStatus" clearable placeholder="还款状态" style="width: 160px" @change="load">
        <el-option label="未还款" :value="0" />
        <el-option label="已还款" :value="1" />
      </el-select>
    </div>

    <el-table :data="loans" border stripe size="large" class="table-card">
      <el-table-column prop="loanId" label="贷款ID" width="92" />
      <el-table-column prop="accountId" label="账户ID" width="96" />
      <el-table-column prop="loanAmount" label="贷款金额" min-width="130">
        <template #default="{ row }"><span class="amount-normal">￥{{ money(row.loanAmount) }}</span></template>
      </el-table-column>
      <el-table-column prop="interestRate" label="利率" width="100">
        <template #default="{ row }">{{ percent(row.interestRate) }}</template>
      </el-table-column>
      <el-table-column prop="loanDate" label="申请日期" width="120" />
      <el-table-column prop="auditStatus" label="审批状态" width="130">
        <template #default="{ row }">
          <el-tag :type="auditTagType(row.auditStatus)" effect="plain" class="modern-tag">
            {{ auditStatusText(row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="auditReason" label="审核原因" min-width="190" show-overflow-tooltip />
      <el-table-column prop="repayStatus" label="还款状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.repayStatus === 1 ? 'success' : 'warning'" effect="plain" class="modern-tag">
            {{ row.repayStatus === 1 ? '已还款' : '未还款' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" :disabled="row.repayStatus === 1 || normalizeAudit(row.auditStatus) !== 'APPROVED'" @click="handleRepay(row)">还款</el-button>
          <el-button link type="success" :disabled="normalizeAudit(row.auditStatus) !== 'PENDING_REVIEW'" @click="handleAudit(row, 'APPROVED')">通过</el-button>
          <el-button link type="danger" :disabled="normalizeAudit(row.auditStatus) !== 'PENDING_REVIEW'" @click="handleAudit(row, 'REJECTED')">拒绝</el-button>
          <el-button link type="warning" @click="handleStatus(row, row.repayStatus === 1 ? 0 : 1)">切换还款</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  applyLoan,
  generateCreditAssessment,
  getLatestCreditAssessment,
  getLoans,
  repayLoan,
  updateLoanAuditStatus,
  updateLoanStatus
} from '../api/bank'

const form = reactive({
  accountId: 1,
  loanAmount: 60000,
  interestRate: 0.045,
  monthlyIncome: 18000,
  age: 35,
  workYears: 10,
  historicalLoanCount: 1,
  overdueCount: 0
})
const filters = reactive({ auditStatus: '', repayStatus: null })
const loans = ref([])
const latestCredit = ref(null)
const maxLoanAmount = ref(0)
const debtRatio = ref(0)
const lastAudit = reactive({ auditResult: '', auditReason: '' })

const creditScore = computed(() => latestCredit.value?.creditScore ?? '--')
const creditLevel = computed(() => latestCredit.value?.creditLevel || 'none')

const load = async () => {
  const params = {}
  if (filters.auditStatus) params.auditStatus = filters.auditStatus
  if (filters.repayStatus !== null && filters.repayStatus !== '') params.repayStatus = filters.repayStatus
  loans.value = await getLoans(params)
}

const refreshLatestCredit = async () => {
  const summary = await getLatestCreditAssessment(form.accountId)
  latestCredit.value = summary?.assessment || null
  maxLoanAmount.value = summary?.maxLoanAmount || 0
  debtRatio.value = summary?.debtRatio || 0
}

const handleGenerateCredit = async () => {
  const assessment = await generateCreditAssessment(form)
  latestCredit.value = assessment
  await refreshLatestCredit()
  ElMessage.success(`征信评分已生成：${assessment.creditScore}分，等级${assessment.creditLevel}`)
}

const handleApply = async () => {
  const result = await applyLoan(form)
  latestCredit.value = result.creditAssessment
  maxLoanAmount.value = result.maxLoanAmount || 0
  debtRatio.value = result.debtRatio || 0
  lastAudit.auditResult = result.auditResult
  lastAudit.auditReason = result.auditReason
  if (result.auditResult === 'APPROVED') {
    ElMessage.success(result.auditReason)
  } else if (result.auditResult === 'PENDING_REVIEW') {
    ElMessage.warning(result.auditReason)
  } else {
    ElMessage.error(result.auditReason)
  }
  await load()
}

const handleRepay = async (row) => {
  await repayLoan(row.loanId)
  ElMessage.success('还款成功')
  await load()
}

const handleStatus = async (row, status) => {
  await updateLoanStatus(row.loanId, status)
  ElMessage.success('还款状态更新成功')
  await load()
}

const handleAudit = async (row, auditStatus) => {
  const auditReason = auditStatus === 'APPROVED' ? '人工审核通过' : '人工审核拒绝'
  await updateLoanAuditStatus(row.loanId, { auditStatus, auditReason })
  ElMessage.success(auditReason)
  await load()
}

onMounted(async () => {
  await load()
  await refreshLatestCredit()
})

const normalizeAudit = (status) => status || 'APPROVED'
const money = (value) => Number(value || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
const percent = (value) => `${(Number(value || 0) * 100).toFixed(2)}%`
const ratioText = (value) => `${(Number(value || 0) * 100).toFixed(2)}%`
const levelText = (level) => {
  const map = { A: 'A 优秀', B: 'B 良好', C: 'C 一般', D: 'D 风险', none: '待生成' }
  return map[level] || '待生成'
}
const auditStatusText = (status) => {
  const map = { APPROVED: '审批通过', REJECTED: '已拒绝', PENDING_REVIEW: '待人工审核' }
  return map[normalizeAudit(status)] || status
}
const auditTagType = (status) => {
  const map = { APPROVED: 'success', REJECTED: 'danger', PENDING_REVIEW: 'warning' }
  return map[normalizeAudit(status)] || 'info'
}
</script>

<style scoped>
.loan-workbench {
  max-width: 1320px;
  margin: 0 auto;
  animation: fadeIn .35s ease-out;
}

.loan-hero,
.table-toolbar,
.action-row {
  display: flex;
  align-items: center;
}

.loan-hero {
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-kicker {
  margin-bottom: 8px;
  color: #60a5fa;
  font-family: Consolas, monospace;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 2px;
}

.credit-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(360px, .65fr);
  gap: 20px;
  margin-bottom: 20px;
}

.loan-panel {
  border: 1px solid var(--border-color);
  border-radius: 16px;
  background: #131926;
  box-shadow: var(--glow-subtle);
  transition: transform .22s ease, border-color .22s ease, box-shadow .22s ease;
}

.loan-panel:hover {
  transform: translateY(-3px);
  border-color: rgba(59, 130, 246, .45);
  box-shadow: 0 16px 42px rgba(0, 0, 0, .46), 0 0 24px rgba(59, 130, 246, .1);
}

.application-panel {
  padding: 22px 24px;
}

.assessment-panel {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 22px;
}

.panel-title {
  margin-bottom: 18px;
  color: #f8fafc;
  font-size: 15px;
  font-weight: 800;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(140px, 1fr));
  gap: 12px 16px;
}

.action-row {
  justify-content: flex-end;
  gap: 10px;
  margin-top: 6px;
}

.score-orbit {
  display: grid;
  place-items: center;
  align-content: center;
  width: 156px;
  height: 156px;
  margin: 4px auto 22px;
  border: 1px solid rgba(59, 130, 246, .35);
  border-radius: 50%;
  background: radial-gradient(circle, rgba(59, 130, 246, .2), rgba(13, 19, 33, .9) 68%);
  box-shadow: inset 0 0 36px rgba(59, 130, 246, .12), 0 0 32px rgba(59, 130, 246, .16);
}

.score-orbit span {
  color: #fff;
  font-size: 42px;
  font-weight: 900;
  line-height: 1;
}

.score-orbit small {
  margin-top: 8px;
  color: #64748b;
}

.score-orbit.level-A {
  border-color: rgba(16, 185, 129, .5);
  box-shadow: inset 0 0 36px rgba(16, 185, 129, .14), 0 0 32px rgba(16, 185, 129, .16);
}

.score-orbit.level-C,
.score-orbit.level-D {
  border-color: rgba(245, 158, 11, .5);
}

.assessment-strip {
  display: grid;
  grid-template-columns: 1fr;
  gap: 10px;
}

.assessment-strip div,
.audit-result {
  padding: 14px;
  border: 1px solid #1f293d;
  border-radius: 10px;
  background: #0d1321;
}

.assessment-strip span,
.audit-result span {
  display: block;
  margin-bottom: 6px;
  color: #64748b;
  font-size: 12px;
}

.assessment-strip strong,
.audit-result strong {
  color: #f8fafc;
  font-size: 16px;
}

.audit-result {
  margin-top: 12px;
}

.audit-result.approved {
  border-color: rgba(16, 185, 129, .35);
}

.audit-result.rejected {
  border-color: rgba(239, 68, 68, .45);
}

.audit-result.pending_review {
  border-color: rgba(245, 158, 11, .45);
}

.table-toolbar {
  justify-content: flex-end;
  gap: 12px;
  margin: 4px 0 14px;
}

@media (max-width: 1080px) {
  .credit-grid,
  .form-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 720px) {
  .loan-hero,
  .action-row,
  .table-toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .credit-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
