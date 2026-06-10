<template>
  <div class="quantum-dashboard">
    <header class="hero-overview">
      <div class="hero-meta">NET WORTH MATRIX / 银行账户资产总矩阵</div>
      <h1 class="hero-val">￥ {{ money(summary.totalDeposit) }}</h1>
      <p class="hero-trend">
        <span class="trend-up">ACTIVE</span>
        当前账户 {{ summary.totalAccount }} 个，交易流水 {{ summary.totalTransaction }} 笔
      </p>
    </header>

    <el-row :gutter="24" class="matrix-grid">
      <el-col :md="8" :sm="24" v-for="card in matrixCards" :key="card.code">
        <div class="luxury-data-box">
          <div class="box-top">
            <span class="box-tag">{{ card.code }}</span>
            <span class="box-percent" :style="{ color: card.color }">{{ card.change }}</span>
          </div>
          <h2 class="box-amount">{{ card.amount }}</h2>
          <div class="box-bottom">{{ card.label }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="chart-card">
          <template #header>月度交易统计</template>
          <div ref="barRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="chart-card">
          <template #header>存款与贷款占比</template>
          <div ref="pieRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="never" class="chart-card">
          <template #header>信用等级分布</template>
          <div ref="creditPieRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="never" class="chart-card">
          <template #header>贷款审批结果</template>
          <div ref="auditBarRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import {
  getCreditLevelDistribution,
  getDepositLoan,
  getLoanAuditStatus,
  getMonthlyTransaction,
  getSummary
} from '../api/bank'

const summary = reactive({
  totalAccount: 0,
  totalDeposit: 0,
  totalLoan: 0,
  totalTransaction: 0
})
const barRef = ref(null)
const pieRef = ref(null)
const creditPieRef = ref(null)
const auditBarRef = ref(null)
let barChart
let pieChart
let creditPieChart
let auditBarChart

const money = (value) => Number(value || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
const matrixCards = computed(() => [
  { code: 'FIAT.CNY', change: 'STABLE', amount: `￥${money(summary.totalDeposit)}`, label: '中央法定本币存管', color: '#10b981' },
  { code: 'LOAN.CNY', change: 'CREDIT', amount: `￥${money(summary.totalLoan)}`, label: '授信贷款资金池', color: '#f59e0b' },
  { code: 'FLOW.NODE', change: 'ONLINE', amount: `${summary.totalTransaction || 0} 笔`, label: `活跃账户 ${summary.totalAccount || 0} 个`, color: '#3b82f6' }
])

const load = async () => {
  const [summaryData, monthlyData, pieData] = await Promise.all([
    getSummary(),
    getMonthlyTransaction(),
    getDepositLoan()
  ])
  const [creditLevelData, auditStatusData] = await Promise.all([
    getCreditLevelDistribution(),
    getLoanAuditStatus()
  ])
  Object.assign(summary, summaryData || {})

  barChart.setOption({
    textStyle: { fontFamily: 'Bahnschrift, Microsoft YaHei, sans-serif' },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(19,25,38,.92)',
      borderColor: '#1f293d',
      borderWidth: 1,
      textStyle: { color: '#f8fafc' },
      extraCssText: 'backdrop-filter: blur(8px); box-shadow: 0 8px 24px rgba(0,0,0,.35);'
    },
    grid: { top: 42, left: 36, right: 24, bottom: 34, containLabel: true },
    xAxis: {
      type: 'category',
      data: monthlyData.map((item) => item.month),
      axisLine: { lineStyle: { color: '#1f293d' } },
      axisTick: { show: false },
      axisLabel: { color: '#64748b' }
    },
    yAxis: {
      type: 'value',
      name: '次数',
      splitLine: { lineStyle: { color: '#1f293d' } },
      axisLabel: { color: '#64748b' },
      nameTextStyle: { color: '#64748b' }
    },
    series: [{
      type: 'bar',
      data: monthlyData.map((item) => item.count),
      barWidth: 28,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#3b82f6' },
          { offset: 1, color: '#60a5fa' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
  pieChart.setOption({
    color: ['#3b82f6', '#10b981'],
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)',
      backgroundColor: 'rgba(19,25,38,.92)',
      borderColor: '#1f293d',
      borderWidth: 1,
      textStyle: { color: '#f8fafc' }
    },
    legend: { bottom: 0, textStyle: { color: '#64748b' } },
    series: [{
      type: 'pie',
      radius: ['44%', '68%'],
      center: ['50%', '45%'],
      data: pieData,
      label: { formatter: '{b}\n{d}%', color: '#94a3b8' },
      itemStyle: { borderColor: '#0b0f19', borderWidth: 2 }
    }]
  })
  creditPieChart.setOption({
    color: ['#10b981', '#3b82f6', '#f59e0b', '#ef4444'],
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)',
      backgroundColor: 'rgba(19,25,38,.92)',
      borderColor: '#1f293d',
      borderWidth: 1,
      textStyle: { color: '#f8fafc' }
    },
    legend: { bottom: 0, textStyle: { color: '#64748b' } },
    series: [{
      type: 'pie',
      radius: ['42%', '70%'],
      center: ['50%', '45%'],
      data: creditLevelData,
      label: { formatter: '{b}\n{d}%', color: '#94a3b8' },
      itemStyle: { borderColor: '#0b0f19', borderWidth: 2 }
    }]
  })
  auditBarChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(19,25,38,.92)',
      borderColor: '#1f293d',
      borderWidth: 1,
      textStyle: { color: '#f8fafc' }
    },
    grid: { top: 42, left: 36, right: 24, bottom: 34, containLabel: true },
    xAxis: {
      type: 'category',
      data: auditStatusData.map((item) => item.name),
      axisLine: { lineStyle: { color: '#1f293d' } },
      axisTick: { show: false },
      axisLabel: { color: '#64748b' }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#1f293d' } },
      axisLabel: { color: '#64748b' }
    },
    series: [{
      type: 'bar',
      data: auditStatusData.map((item) => item.value),
      barWidth: 34,
      itemStyle: {
        color: (params) => ['#10b981', '#ef4444', '#f59e0b'][params.dataIndex] || '#3b82f6',
        borderRadius: [5, 5, 0, 0]
      }
    }]
  })
}

const resize = () => {
  barChart?.resize()
  pieChart?.resize()
  creditPieChart?.resize()
  auditBarChart?.resize()
}

onMounted(async () => {
  await nextTick()
  barChart = echarts.init(barRef.value)
  pieChart = echarts.init(pieRef.value)
  creditPieChart = echarts.init(creditPieRef.value)
  auditBarChart = echarts.init(auditBarRef.value)
  window.addEventListener('resize', resize)
  await load()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  barChart?.dispose()
  pieChart?.dispose()
  creditPieChart?.dispose()
  auditBarChart?.dispose()
})
</script>

<style scoped>
.quantum-dashboard {
  max-width: 1280px;
  margin: 0 auto;
  animation: fadeIn .35s ease-out;
}

.hero-overview {
  margin-bottom: 48px;
}

.hero-meta {
  margin-bottom: 12px;
  color: var(--text-muted);
  font-family: Consolas, monospace;
  font-size: 12px;
  letter-spacing: 3px;
}

.hero-val {
  margin: 0 0 16px;
  color: #fff;
  font-size: 56px;
  font-weight: 850;
  letter-spacing: -2px;
}

.hero-trend {
  margin: 0;
  color: #475569;
  font-size: 14px;
}

.trend-up {
  margin-right: 8px;
  color: #10b981;
  font-weight: 800;
}

.matrix-grid {
  row-gap: 20px;
}

.luxury-data-box {
  min-height: 168px;
  padding: 32px;
  border: 1px solid #1f293d;
  border-radius: 20px;
  background: #131926;
  transition: all .3s cubic-bezier(.16, 1, .3, 1);
  cursor: default;
}

.luxury-data-box:hover {
  transform: translateY(-4px);
  border-color: #3b82f6;
  box-shadow: 0 12px 40px rgba(59, 130, 246, .18), inset 0 0 24px rgba(59, 130, 246, .04);
}

.luxury-data-box:hover .box-tag {
  color: #bfdbfe;
  border-color: rgba(59, 130, 246, .55);
}

.luxury-data-box:hover .box-amount {
  color: #dbeafe;
}

.box-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.box-tag {
  padding: 4px 10px;
  border: 1px solid #1f293d;
  border-radius: 6px;
  color: #94a3b8;
  background: #0d1321;
  font-family: Consolas, monospace;
  font-size: 11px;
}

.box-percent {
  font-size: 12px;
  font-weight: 800;
}

.box-amount {
  margin: 0 0 12px;
  color: #fff;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -.5px;
}

.box-bottom {
  color: #475569;
  font-size: 12px;
}

.chart-row {
  margin-top: 24px;
  row-gap: 20px;
}

.chart-card {
  min-height: 438px;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
