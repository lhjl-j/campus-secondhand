<template>
  <div class="admin-dashboard">
    <div class="admin-header">
      <h1>管理员控制面板</h1>
      <p>欢迎回来，{{ user?.username }}</p>
    </div>

    <div class="admin-menu">
      <router-link to="/admin/users" class="menu-item">
        <span class="menu-icon">👥</span>
        <span>用户管理</span>
      </router-link>
      <router-link to="/admin/products" class="menu-item">
        <span class="menu-icon">📦</span>
        <span>商品管理</span>
      </router-link>
      <router-link to="/admin/orders" class="menu-item">
        <span class="menu-icon">📋</span>
        <span>订单管理</span>
      </router-link>
      <router-link to="/admin/categories" class="menu-item">
        <span class="menu-icon">📁</span>
        <span>分类管理</span>
      </router-link>
      <router-link to="/admin/messages" class="menu-item">
        <span class="menu-icon">💬</span>
        <span>消息管理</span>
      </router-link>
      <router-link to="/" class="menu-item">
        <span class="menu-icon">🏠</span>
        <span>返回首页</span>
      </router-link>
    </div>

    <div class="admin-stats">
      <div class="stat-card">
        <h3>用户总数</h3>
        <p class="stat-number">{{ userCount }}</p>
      </div>
      <div class="stat-card">
        <h3>商品总数</h3>
        <p class="stat-number">{{ productCount }}</p>
      </div>
      <div class="stat-card">
        <h3>订单总数</h3>
        <p class="stat-number">{{ orderCount }}</p>
      </div>
      <div class="stat-card">
        <h3>消息总数</h3>
        <p class="stat-number">{{ messageCount }}</p>
      </div>
    </div>

    <div class="admin-stats">
      <div class="stat-card">
        <h3>今日新增用户</h3>
        <p class="stat-number accent">{{ todayNewUsers }}</p>
      </div>
      <div class="stat-card">
        <h3>今日新增商品</h3>
        <p class="stat-number accent">{{ todayNewProducts }}</p>
      </div>
      <div class="stat-card">
        <h3>待处理订单</h3>
        <p class="stat-number accent">{{ pendingOrders }}</p>
      </div>
    </div>

    <div class="panel">
      <h2>近 7 日成交量</h2>
      <div class="chart">
        <div class="bar-col" v-for="d in last7Days" :key="d.date">
          <div class="bar" :style="{ height: barHeight(d.count) }">
            <span class="bar-value">{{ d.count }}</span>
          </div>
          <span class="bar-date">{{ shortDate(d.date) }}</span>
        </div>
      </div>
    </div>

    <div class="panel">
      <h2>分类商品占比</h2>
      <div class="cat-row" v-for="c in categoryShare" :key="c.category">
        <span class="cat-label">{{ categoryLabel(c.category) }}</span>
        <div class="cat-bar">
          <div class="cat-bar-fill" :style="{ width: (c.ratio || 0) + '%' }"></div>
        </div>
        <span class="cat-meta">{{ c.count }} 件 · {{ c.ratio }}%</span>
      </div>
      <p v-if="!categoryShare.length" class="empty">暂无分类数据</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { categoryLabel } from '../../utils/categories'

const user = ref(JSON.parse(localStorage.getItem('user') || sessionStorage.getItem('user') || '{}'))

const userCount = ref(0)
const productCount = ref(0)
const orderCount = ref(0)
const messageCount = ref(0)
const todayNewUsers = ref(0)
const todayNewProducts = ref(0)
const pendingOrders = ref(0)
const last7Days = ref([])
const categoryShare = ref([])

const maxCount = computed(() => {
  const max = Math.max(...last7Days.value.map((d) => d.count || 0), 1)
  return max
})

const barHeight = (count) => {
  const c = count || 0
  if (c === 0) return '4%'
  return Math.max((c / maxCount.value) * 100, 8) + '%'
}

const shortDate = (iso) => (iso ? iso.slice(5) : '')

const fetchStats = async () => {
  try {
    const token = localStorage.getItem('token') || sessionStorage.getItem('token')
    const statsResponse = await axios.get('/api/admin/stats', {
      headers: { Authorization: `Bearer ${token}` }
    })
    const d = statsResponse.data && statsResponse.data.data ? statsResponse.data.data : {}
    userCount.value = d.userCount || 0
    productCount.value = d.productCount || 0
    orderCount.value = d.orderCount || 0
    messageCount.value = d.messageCount || 0
    todayNewUsers.value = d.todayNewUsers || 0
    todayNewProducts.value = d.todayNewProducts || 0
    pendingOrders.value = d.pendingOrders || 0
    last7Days.value = d.last7Days || []
    categoryShare.value = d.categoryShare || []
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.admin-dashboard {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.admin-header {
  text-align: center;
  margin-bottom: 40px;
}

.admin-header h1 {
  font-size: 2.5rem;
  color: #333;
  margin-bottom: 10px;
}

.admin-header p {
  font-size: 1.2rem;
  color: #666;
}

.admin-menu {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 10px;
  text-decoration: none;
  color: #333;
  transition: all 0.3s ease;
  min-width: 150px;
}

.menu-item:hover {
  background-color: #e0e0e0;
  transform: translateY(-5px);
}

.menu-icon {
  font-size: 2rem;
  margin-bottom: 10px;
}

.admin-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 24px;
}

.stat-card {
  background-color: #fff;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.stat-card h3 {
  font-size: 1.2rem;
  color: #666;
  margin-bottom: 10px;
}

.stat-number {
  font-size: 3rem;
  font-weight: bold;
  color: #333;
}

.stat-number.accent {
  color: #2563eb;
}

.panel {
  background-color: #fff;
  padding: 24px 30px;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-top: 24px;
}

.panel h2 {
  font-size: 1.3rem;
  color: #333;
  margin-bottom: 20px;
}

.chart {
  display: flex;
  align-items: flex-end;
  gap: 16px;
  height: 180px;
}

.bar-col {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  height: 100%;
}

.bar {
  width: 60%;
  max-width: 48px;
  background-color: #2563eb;
  border-radius: 6px 6px 0 0;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  min-height: 4%;
}

.bar-value {
  color: #fff;
  font-size: 0.85rem;
  margin-top: 4px;
}

.bar-date {
  margin-top: 8px;
  font-size: 0.8rem;
  color: #666;
}

.cat-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.cat-label {
  width: 130px;
  flex-shrink: 0;
  font-size: 0.95rem;
  color: #333;
}

.cat-bar {
  flex: 1;
  height: 12px;
  background-color: #eef2f7;
  border-radius: 6px;
  overflow: hidden;
}

.cat-bar-fill {
  height: 100%;
  background-color: #2563eb;
  border-radius: 6px;
}

.cat-meta {
  width: 110px;
  flex-shrink: 0;
  text-align: right;
  font-size: 0.9rem;
  color: #666;
}

.empty {
  color: #999;
  font-size: 0.95rem;
}
</style>
