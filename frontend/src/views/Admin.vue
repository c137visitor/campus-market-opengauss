<template>
  <div class="admin-page">
    <el-card>
      <h3 class="section-title">平台概览</h3>
      <div class="stat-grid">
        <div class="stat-card"><div class="num">{{ stats.studentCount ?? '-' }}</div><div class="label">注册学生</div></div>
        <div class="stat-card"><div class="num">{{ stats.onSaleCount ?? '-' }}</div><div class="label">在售商品</div></div>
        <div class="stat-card"><div class="num">{{ stats.orderCount ?? '-' }}</div><div class="label">订单总数</div></div>
        <div class="stat-card"><div class="num">¥{{ stats.dealAmount ?? '-' }}</div><div class="label">累计成交额</div></div>
        <div class="stat-card warn"><div class="num">{{ stats.pendingReportCount ?? '-' }}</div><div class="label">待处理举报</div></div>
      </div>

      <h3 class="section-title">分类销售统计（数据库视图 v_category_stat）</h3>
      <el-table :data="stats.categoryStat || []" stripe size="small">
        <el-table-column prop="name" label="分类" width="120" />
        <el-table-column prop="onSaleCnt" label="在售" width="100" />
        <el-table-column prop="soldCnt" label="已售" width="100" />
        <el-table-column prop="dealCnt" label="成交订单" width="100" />
        <el-table-column prop="dealAmount" label="成交额" width="120" />
      </el-table>
    </el-card>

    <el-card class="manage-card">
      <el-tabs v-model="tab" @tab-change="onTabChange">
        <el-tab-pane label="用户管理" name="users">
          <el-table :data="users.records" stripe>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="username" label="用户名" width="140" />
            <el-table-column prop="nickname" label="昵称" width="120" />
            <el-table-column prop="phone" label="手机号" width="140" />
            <el-table-column label="角色" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="row.role === 'admin' ? 'danger' : 'info'">
                  {{ row.role === 'admin' ? '管理员' : '学生' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '正常' : '已封禁' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="110">
              <template #default="{ row }">
                <el-button v-if="row.role !== 'admin' && row.status === 1" link type="danger" @click="ban(row)">封禁</el-button>
                <el-button v-if="row.role !== 'admin' && row.status === 0" link type="success" @click="unban(row)">解封</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-if="users.total > 10" background layout="prev, pager, next, total"
                         :total="users.total" :page-size="10" @current-change="loadUsers" />
        </el-tab-pane>

        <el-tab-pane label="商品管理" name="goods">
          <el-table :data="goods.records" stripe>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="商品" min-width="180" show-overflow-tooltip />
            <el-table-column prop="sellerNickname" label="卖家" width="100" />
            <el-table-column label="价格" width="90">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="GOODS_STATUS[row.status].type">{{ GOODS_STATUS[row.status].text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button v-if="row.status === 1" link type="danger" @click="off(row)">强制下架</el-button>
                <el-button v-if="row.status === 0" link type="success" @click="on(row)">恢复上架</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-if="goods.total > 10" background layout="prev, pager, next, total"
                         :total="goods.total" :page-size="10" @current-change="loadGoods" />
        </el-tab-pane>

        <el-tab-pane label="订单管理" name="orders">
          <el-table :data="orders.records" stripe>
            <el-table-column prop="orderNo" label="订单号" width="200" />
            <el-table-column prop="goodsTitle" label="商品" min-width="160" show-overflow-tooltip />
            <el-table-column prop="buyerNickname" label="买家" width="100" />
            <el-table-column prop="sellerNickname" label="卖家" width="100" />
            <el-table-column label="金额" width="90">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="ORDER_STATUS[row.status].type">{{ ORDER_STATUS[row.status].text }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-if="orders.total > 10" background layout="prev, pager, next, total"
                         :total="orders.total" :page-size="10" @current-change="loadOrders" />
        </el-tab-pane>

        <el-tab-pane label="举报管理" name="reports">
          <el-table :data="reports.records" stripe>
            <el-table-column prop="goodsTitle" label="商品" min-width="160" show-overflow-tooltip />
            <el-table-column prop="reporterNickname" label="举报人" width="100" />
            <el-table-column prop="reason" label="理由" min-width="180" show-overflow-tooltip />
            <el-table-column label="商品状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="GOODS_STATUS[row.goodsStatus].type">{{ GOODS_STATUS[row.goodsStatus].text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="举报状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === 0 ? 'warning' : row.status === 1 ? 'success' : 'info'">
                  {{ row.status === 0 ? '待处理' : row.status === 1 ? '已处理' : '已驳回' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" link type="danger" @click="handle(row)">处理并下架</el-button>
                <el-button v-if="row.status === 0" link type="info" @click="reject(row)">驳回</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-if="reports.total > 10" background layout="prev, pager, next, total"
                         :total="reports.total" :page-size="10" @current-change="loadReports" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminStats, adminUsers, banUser, unbanUser, adminGoods, adminOffGoods,
  adminOnGoods, adminOrders, adminReports, handleReport, rejectReport
} from '../api'
import { GOODS_STATUS, ORDER_STATUS } from '../utils'

const tab = ref('users')
const stats = reactive({})
const users = reactive({ records: [], total: 0 })
const goods = reactive({ records: [], total: 0 })
const orders = reactive({ records: [], total: 0 })
const reports = reactive({ records: [], total: 0 })

async function loadStats() {
  Object.assign(stats, await adminStats())
}

async function loadUsers(page = 1) {
  const data = await adminUsers({ page, size: 10 })
  users.records = data.records
  users.total = Number(data.total)
}

async function loadGoods(page = 1) {
  const data = await adminGoods({ page, size: 10 })
  goods.records = data.records
  goods.total = Number(data.total)
}

async function loadOrders(page = 1) {
  const data = await adminOrders({ page, size: 10 })
  orders.records = data.records
  orders.total = Number(data.total)
}

async function loadReports(page = 1) {
  const data = await adminReports({ page, size: 10 })
  reports.records = data.records
  reports.total = Number(data.total)
}

function onTabChange(name) {
  if (name === 'users') loadUsers()
  if (name === 'goods') loadGoods()
  if (name === 'orders') loadOrders()
  if (name === 'reports') loadReports()
}

async function ban(row) {
  await ElMessageBox.confirm(`确定封禁用户「${row.nickname}」吗？封禁后无法登录`, '提示', { type: 'warning' })
  await banUser(row.id)
  ElMessage.success('已封禁')
  loadUsers()
  loadStats()
}

async function unban(row) {
  await unbanUser(row.id)
  ElMessage.success('已解封')
  loadUsers()
  loadStats()
}

async function off(row) {
  await ElMessageBox.confirm(`确定强制下架「${row.title}」吗？`, '提示', { type: 'warning' })
  await adminOffGoods(row.id)
  ElMessage.success('已下架')
  loadGoods()
  loadStats()
}

async function on(row) {
  await adminOnGoods(row.id)
  ElMessage.success('已恢复上架')
  loadGoods()
  loadStats()
}

async function handle(row) {
  await ElMessageBox.confirm('处理举报并强制下架该商品？', '提示', { type: 'warning' })
  await handleReport(row.id)
  ElMessage.success('举报已处理，商品已下架')
  loadReports()
  loadStats()
}

async function reject(row) {
  await rejectReport(row.id)
  ElMessage.success('举报已驳回')
  loadReports()
  loadStats()
}

onMounted(() => {
  loadStats()
  loadUsers()
})
</script>

<style scoped>
.admin-page { display: flex; flex-direction: column; gap: 16px; }
.section-title { margin: 12px 0; }
.section-title:not(:first-child) { margin-top: 24px; }
.stat-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 14px; }
@media (max-width: 900px) { .stat-grid { grid-template-columns: repeat(2, 1fr); } }
.stat-card {
  background: #f0f7ff;
  border: 1px solid #d9ecff;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}
.stat-card.warn { background: #fdf6ec; border-color: #faecd8; }
.stat-card .num { font-size: 24px; font-weight: 700; color: #409eff; }
.stat-card.warn .num { color: #e6a23c; }
.stat-card .label { color: #909399; font-size: 13px; margin-top: 6px; }
</style>
