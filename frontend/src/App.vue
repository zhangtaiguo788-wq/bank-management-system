<template>
  <div v-if="!loggedIn" class="login-page">
    <div class="login-card">
      <div class="premium-badge">SECURE DEPOSIT</div>
      <div class="login-title">DIGITAL BANK</div>
      <div class="login-subtitle">数字账户全矩阵管控中心</div>
        <el-form :model="loginForm" label-position="top" size="large" @keyup.enter="handleLogin">
          <el-form-item label="用户名">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-button type="primary" class="login-button" @click="handleLogin">登录系统</el-button>
        </el-form>
        <div class="login-hint">默认账号：user / 123456</div>
    </div>
  </div>

  <div v-else class="layout">
    <header class="cyber-header">
      <div class="header-brand">
        <span class="quantum-logo"></span>
        <span class="brand-name">BANK MATRIX</span>
      </div>
      <div class="header-user">
        <span class="pulse-indicator"></span>
        <span class="user-role">SECURE NODE // USER</span>
        <el-button type="primary" plain @click="logout">退出登录</el-button>
      </div>
    </header>

    <div class="main-viewport">
      <aside class="cyber-aside">
        <nav class="pure-nav">
          <button v-for="item in menus" :key="item.key" class="nav-anchor" :class="{ 'anchor-active': activeMenu === item.key }" @click="activeMenu = item.key">
            <span class="nav-num">{{ item.num }}</span>
            <span>{{ item.label }}</span>
          </button>
        </nav>
      </aside>

      <main class="main">
        <transition name="hyper-fade" mode="out-in">
          <component :is="currentView" :key="activeMenu" />
        </transition>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { login } from './api/bank'
import DashboardView from './views/DashboardView.vue'
import AccountsView from './views/AccountsView.vue'
import TransactionsView from './views/TransactionsView.vue'
import LoansView from './views/LoansView.vue'
import RecordsView from './views/RecordsView.vue'
import LogsView from './views/LogsView.vue'

const activeMenu = ref('dashboard')
const loggedIn = ref(false)
const loginForm = ref({
  username: 'user',
  password: '123456'
})

const menus = [
  { key: 'dashboard', num: '01', label: '总览资产看板' },
  { key: 'accounts', num: '02', label: '核心账户集群' },
  { key: 'transactions', num: '03', label: '存取款终端' },
  { key: 'loans', num: '04', label: '资本授信矩阵' },
  { key: 'records', num: '05', label: '实时流水分流' },
  { key: 'logs', num: '06', label: '审计日志节点' }
]

const viewMap = {
  dashboard: DashboardView,
  accounts: AccountsView,
  transactions: TransactionsView,
  loans: LoansView,
  records: RecordsView,
  logs: LogsView
}

const currentView = computed(() => viewMap[activeMenu.value] || DashboardView)

const handleLogin = async () => {
  await login(loginForm.value)
  localStorage.setItem('bank_username', loginForm.value.username)
  loggedIn.value = true
  ElMessage.success('登录成功')
}

const logout = () => {
  localStorage.removeItem('bank_username')
  loggedIn.value = false
  activeMenu.value = 'dashboard'
}
</script>

<style scoped>
.login-page {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background:
    radial-gradient(circle at 12% 12%, rgba(59, 130, 246, .16), transparent 32%),
    radial-gradient(circle at 88% 86%, rgba(16, 185, 129, .10), transparent 30%),
    #05070f;
  overflow: hidden;
}

.login-card {
  position: relative;
  width: min(440px, calc(100vw - 32px));
  padding: 48px;
  border: 1px solid rgba(255, 255, 255, .06);
  border-radius: 24px;
  background: rgba(19, 25, 38, .64);
  box-shadow: 0 20px 50px rgba(0, 0, 0, .5);
  backdrop-filter: blur(20px);
  transition: transform .25s ease, box-shadow .25s ease, border-color .25s ease;
}

.login-card:hover {
  transform: translateY(-4px);
  border-color: rgba(59, 130, 246, .28);
  box-shadow: 0 26px 60px rgba(0, 0, 0, .58), 0 0 36px rgba(59, 130, 246, .12);
}

.premium-badge {
  display: inline-block;
  margin-bottom: 16px;
  padding: 4px 12px;
  border-radius: 100px;
  color: #60a5fa;
  background: rgba(59, 130, 246, .15);
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 2px;
}

.login-title {
  margin: 0 0 8px;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: -1px;
  color: #f8fafc;
}

.login-subtitle {
  margin: 0 0 38px;
  color: #64748b;
}

.login-button {
  width: 100%;
  margin-top: 12px;
  font-weight: 700;
  transition: transform .2s ease, box-shadow .2s ease;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(59, 130, 246, .22);
}

.login-hint {
  margin-top: 14px;
  color: #6b7280;
  font-size: 13px;
  text-align: center;
}

.layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: #090d16;
}

.cyber-header {
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 72px;
  padding: 0 40px;
  border-bottom: 1px solid #1f293d;
  background: rgba(9, 13, 22, .78);
  backdrop-filter: blur(12px);
}

.header-brand,
.header-user {
  display: flex;
  align-items: center;
}

.header-brand {
  gap: 10px;
}

.quantum-logo {
  display: inline-flex;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: linear-gradient(135deg, #3b82f6, #10b981);
  box-shadow: 0 0 22px rgba(59, 130, 246, .35);
  transition: transform .22s ease, box-shadow .22s ease;
}

.header-brand:hover .quantum-logo {
  transform: rotate(8deg) scale(1.06);
  box-shadow: 0 0 30px rgba(59, 130, 246, .52);
}

.brand-name {
  font-size: 15px;
  font-weight: 800;
  letter-spacing: 2px;
  color: #f8fafc;
}

.header-user {
  gap: 14px;
}

.pulse-indicator {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #10b981;
  box-shadow: 0 0 10px #10b981;
}

.user-role {
  color: #10b981;
  font-family: Consolas, monospace;
  font-size: 11px;
  letter-spacing: 1px;
}

.main-viewport {
  flex: 1;
  display: flex;
  min-height: 0;
  overflow: hidden;
}

.cyber-aside {
  width: 260px;
  padding: 40px 24px;
  background: #090d16;
}

.pure-nav {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.nav-anchor {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
  padding: 14px 16px;
  border: 0;
  border-radius: 12px;
  color: #475569;
  background: transparent;
  font-size: 14px;
  font-weight: 700;
  text-align: left;
  cursor: pointer;
  transition: all .25s ease;
}

.nav-num {
  margin-right: 12px;
  color: #334155;
  font-family: Consolas, monospace;
  font-size: 11px;
}

.nav-anchor:hover {
  color: #94a3b8;
  background: rgba(255, 255, 255, .03);
  transform: translateX(4px);
}

.anchor-active {
  color: #fff;
  background: #131926;
  box-shadow: inset 0 0 0 1px #1f293d;
}

.nav-anchor::after {
  content: "";
  position: absolute;
  right: 14px;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: transparent;
  transition: background .2s ease, box-shadow .2s ease;
}

.nav-anchor:hover::after,
.anchor-active::after {
  background: #3b82f6;
  box-shadow: 0 0 12px #3b82f6;
}

.anchor-active .nav-num {
  color: #3b82f6;
}

.main {
  flex: 1;
  padding: 40px;
  overflow-y: auto;
  background: #0b0f19;
}

.hyper-fade-enter-active,
.hyper-fade-leave-active {
  transition: all .35s cubic-bezier(.16, 1, .3, 1);
}

.hyper-fade-enter-from,
.hyper-fade-leave-to {
  opacity: 0;
  transform: scale(.99) translateY(4px);
}
</style>
