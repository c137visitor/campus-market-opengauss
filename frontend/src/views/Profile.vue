<template>
  <div class="profile-page">
    <el-card class="info-card">
      <div class="avatar">{{ (user?.nickname || '?')[0] }}</div>
      <div class="info">
        <div class="nickname">
          {{ user?.nickname }}
          <el-tag v-if="user?.role === 'admin'" size="small" type="danger">管理员</el-tag>
        </div>
        <div class="meta">用户名：{{ user?.username }}</div>
        <div class="meta">手机号：{{ user?.phone || '未填写' }}</div>
      </div>
      <el-button type="primary" plain size="small" @click="editVisible = true">编辑资料</el-button>
    </el-card>

    <el-card>
      <el-tabs v-model="tab" @tab-change="onTabChange">
        <el-tab-pane label="我发布的" name="published">
          <el-table :data="published.records" stripe>
            <el-table-column prop="title" label="商品" min-width="180" show-overflow-tooltip />
            <el-table-column prop="categoryName" label="分类" width="100" />
            <el-table-column label="价格" width="100">
              <template #default="{ row }"><span style="color:#f56c6c">¥{{ row.price }}</span></template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="GOODS_STATUS[row.status].type">{{ GOODS_STATUS[row.status].text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="viewCount" label="浏览" width="80" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button link type="primary" @click="$router.push(`/goods/${row.id}`)">查看</el-button>
                <el-button v-if="row.status === 1" link type="warning" @click="offMine(row)">下架</el-button>
                <el-button v-if="row.status === 0" link type="success" @click="onMine(row)">上架</el-button>
                <el-button v-if="row.status !== 2" link @click="$router.push(`/publish?id=${row.id}`)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-if="published.total > 10" background layout="prev, pager, next, total"
                         :total="published.total" :page-size="10" @current-change="loadPublished" />
        </el-tab-pane>

        <el-tab-pane label="我买到的" name="bought">
          <OrderTable :list="bought.records" mode="buyer" @refresh="loadBought()" />
          <el-pagination v-if="bought.total > 10" background layout="prev, pager, next, total"
                         :total="bought.total" :page-size="10" @current-change="loadBought" />
        </el-tab-pane>

        <el-tab-pane label="我卖出的" name="sold">
          <OrderTable :list="sold.records" mode="seller" @refresh="loadSold()" />
          <el-pagination v-if="sold.total > 10" background layout="prev, pager, next, total"
                         :total="sold.total" :page-size="10" @current-change="loadSold" />
        </el-tab-pane>

        <el-tab-pane label="我的收藏" name="favorites">
          <el-table :data="favorites.list" stripe>
            <el-table-column prop="title" label="商品" min-width="200" show-overflow-tooltip />
            <el-table-column prop="categoryName" label="分类" width="100" />
            <el-table-column label="价格" width="100">
              <template #default="{ row }"><span style="color:#f56c6c">¥{{ row.price }}</span></template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="GOODS_STATUS[row.status].type">{{ GOODS_STATUS[row.status].text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button link type="primary" @click="$router.push(`/goods/${row.goodsId}`)">查看</el-button>
                <el-button link type="danger" @click="removeFav(row)">取消收藏</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="editVisible" title="编辑资料" width="400px">
      <el-form :model="editForm" label-width="70px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" maxlength="20" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" maxlength="20" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import OrderTable from '../components/OrderTable.vue'
import { getMe, updateMe, myGoods, boughtOrders, soldOrders, myFavorites,
         offGoods, onGoods, removeFavorite } from '../api'
import { store } from '../store'
import { GOODS_STATUS } from '../utils'

const user = computed(() => store.user)

const tab = ref('published')
const published = reactive({ records: [], total: 0 })
const bought = reactive({ records: [], total: 0 })
const sold = reactive({ records: [], total: 0 })
const favorites = reactive({ list: [], total: 0 })

const editVisible = ref(false)
const editForm = reactive({ nickname: '', phone: '' })

async function loadPublished(page = 1) {
  const data = await myGoods({ page, size: 10 })
  published.records = data.records
  published.total = Number(data.total)
}

async function loadBought(page = 1) {
  const data = await boughtOrders({ page, size: 10 })
  bought.records = data.records
  bought.total = Number(data.total)
}

async function loadSold(page = 1) {
  const data = await soldOrders({ page, size: 10 })
  sold.records = data.records
  sold.total = Number(data.total)
}

async function loadFavorites() {
  const data = await myFavorites({ page: 1, size: 100 })
  favorites.list = data.list
  favorites.total = data.total
}

function onTabChange(name) {
  if (name === 'published') loadPublished()
  if (name === 'bought') loadBought()
  if (name === 'sold') loadSold()
  if (name === 'favorites') loadFavorites()
}

async function offMine(row) {
  await ElMessageBox.confirm('确定下架该商品吗？', '提示', { type: 'warning' })
  await offGoods(row.id)
  ElMessage.success('已下架')
  loadPublished()
}

async function onMine(row) {
  await onGoods(row.id)
  ElMessage.success('已重新上架')
  loadPublished()
}

async function removeFav(row) {
  await removeFavorite(row.goodsId)
  ElMessage.success('已取消收藏')
  loadFavorites()
}

async function saveProfile() {
  if (!editForm.nickname.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  await updateMe({ nickname: editForm.nickname.trim(), phone: editForm.phone })
  const me = await getMe()
  store.user = { ...store.user, nickname: me.nickname, phone: me.phone }
  localStorage.setItem('user', JSON.stringify(store.user))
  editVisible.value = false
  ElMessage.success('资料已更新')
}

onMounted(async () => {
  loadPublished()
  const me = await getMe()
  editForm.nickname = me.nickname
  editForm.phone = me.phone || ''
})
</script>

<style scoped>
.profile-page { display: flex; flex-direction: column; gap: 16px; }
.info-card :deep(.el-card__body) { display: flex; align-items: center; gap: 20px; }
.avatar {
  width: 56px; height: 56px; border-radius: 50%;
  background: #409eff; color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 24px; font-weight: 600;
}
.info { flex: 1; }
.nickname { font-size: 18px; font-weight: 600; display: flex; align-items: center; gap: 8px; }
.meta { color: #909399; font-size: 13px; margin-top: 4px; }
</style>
