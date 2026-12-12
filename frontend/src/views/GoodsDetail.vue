<template>
  <div v-if="goods" class="detail-page">
    <el-card class="detail-card">
      <div class="head">
        <h2 class="title">{{ goods.title }}</h2>
        <el-tag :type="GOODS_STATUS[goods.status].type">{{ GOODS_STATUS[goods.status].text }}</el-tag>
      </div>

      <div class="meta">
        <span>卖家：{{ goods.sellerNickname }}</span>
        <span>分类：{{ goods.categoryName }}</span>
        <span>浏览：{{ goods.viewCount }} 次</span>
        <span>发布时间：{{ formatTime(goods.createdAt) }}</span>
      </div>

      <div class="price-box">
        <span class="price">¥{{ goods.price }}</span>
        <span v-if="goods.originalPrice" class="original">原价 ¥{{ goods.originalPrice }}</span>
      </div>

      <div v-if="tags.length" class="tags">
        <el-tag v-for="t in tags" :key="t" size="small" effect="plain">{{ t }}</el-tag>
      </div>

      <el-divider content-position="left">商品描述</el-divider>
      <p class="description">{{ goods.description || '卖家很懒，什么都没写~' }}</p>

      <div class="actions">
        <template v-if="isMine">
          <el-button type="primary" plain @click="$router.push(`/publish?id=${goods.id}`)">编辑商品</el-button>
          <el-button v-if="goods.status === 1" type="warning" plain @click="doOff">下架商品</el-button>
          <el-button v-if="goods.status === 0" type="success" plain @click="doOn">重新上架</el-button>
        </template>
        <template v-else>
          <el-button :type="favorited ? 'info' : 'default'" @click="toggleFavorite">
            <el-icon><Star /></el-icon>&nbsp;{{ favorited ? '取消收藏' : '收藏' }}
          </el-button>
          <el-button type="danger" @click="buyVisible = true" :disabled="goods.status !== 1">
            立即购买
          </el-button>
          <el-button type="warning" plain @click="reportVisible = true">举报</el-button>
        </template>
      </div>
    </el-card>

    <el-dialog v-model="buyVisible" title="确认下单" width="380px">
      <p>确认以 <b style="color:#f56c6c">¥{{ goods.price }}</b> 的价格购买「{{ goods.title }}」吗？</p>
      <template #footer>
        <el-button @click="buyVisible = false">再想想</el-button>
        <el-button type="danger" :loading="buying" @click="doBuy">确认下单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reportVisible" title="举报商品" width="420px">
      <el-input v-model="reportReason" type="textarea" :rows="3" maxlength="200" show-word-limit
                placeholder="请描述举报理由（虚假商品、违禁物品等）" />
      <p class="report-tip">同一商品收到 3 条待处理举报将被系统自动下架</p>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="danger" @click="doReport">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getGoodsDetail, offGoods, onGoods, createOrder,
  addFavorite, removeFavorite, submitReport
} from '../api'
import { store } from '../store'
import { formatTime, parseTags, GOODS_STATUS } from '../utils'

const route = useRoute()
const router = useRouter()
const goods = ref(null)
const favorited = ref(false)
const buyVisible = ref(false)
const buying = ref(false)
const reportVisible = ref(false)
const reportReason = ref('')

const tags = computed(() => parseTags(goods.value?.tags))
const isMine = computed(() => store.user?.id && store.user.id === goods.value?.sellerId)

async function load() {
  goods.value = await getGoodsDetail(route.params.id)
}

function requireLogin() {
  if (!store.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

function toggleFavorite() {
  if (!requireLogin()) return
  if (favorited.value) {
    removeFavorite(goods.value.id).then(() => {
      favorited.value = false
      ElMessage.success('已取消收藏')
    })
  } else {
    addFavorite(goods.value.id).then(() => {
      favorited.value = true
      ElMessage.success('收藏成功')
    })
  }
}

async function doBuy() {
  buying.value = true
  try {
    const data = await createOrder({ goodsId: goods.value.id })
    buyVisible.value = false
    await ElMessageBox.alert(`下单成功！订单号：${data.orderNo}`, '购买成功', { type: 'success' })
    load()
  } finally {
    buying.value = false
  }
}

function doReport() {
  if (!requireLogin()) return
  if (!reportReason.value.trim()) {
    ElMessage.warning('请填写举报理由')
    return
  }
  submitReport({ goodsId: goods.value.id, reason: reportReason.value.trim() }).then(() => {
    reportVisible.value = false
    reportReason.value = ''
    ElMessage.success('举报已提交，感谢您的监督')
  })
}

async function doOff() {
  await ElMessageBox.confirm('确定下架该商品吗？', '提示', { type: 'warning' })
  await offGoods(goods.value.id)
  ElMessage.success('已下架')
  load()
}

async function doOn() {
  await onGoods(goods.value.id)
  ElMessage.success('已重新上架')
  load()
}

onMounted(load)
</script>

<style scoped>
.detail-card { padding: 10px 20px; }
.head { display: flex; align-items: center; gap: 14px; }
.title { font-size: 24px; }
.meta { display: flex; gap: 24px; color: #909399; font-size: 13px; margin-top: 12px; }
.price-box {
  background: #fdf6f6;
  border-radius: 8px;
  padding: 16px 20px;
  margin-top: 16px;
  display: flex;
  align-items: baseline;
  gap: 14px;
}
.price { color: #f56c6c; font-size: 32px; font-weight: 700; }
.original { color: #c0c4cc; text-decoration: line-through; }
.tags { margin-top: 14px; display: flex; gap: 8px; }
.description { color: #303133; line-height: 1.8; white-space: pre-wrap; min-height: 60px; }
.actions { margin-top: 24px; display: flex; gap: 12px; }
.report-tip { color: #e6a23c; font-size: 12px; margin-top: 8px; }
</style>
