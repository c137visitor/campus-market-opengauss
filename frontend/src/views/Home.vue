<template>
  <div>
    <div class="banner">
      <h1>校园二手集市</h1>
      <p>教材 · 数码 · 生活好物，让闲置在校园里流转起来</p>
    </div>

    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索商品标题或描述" clearable style="width: 280px"
                @keyup.enter="load(1)" @clear="load(1)">
        <template #append>
          <el-button @click="load(1)"><el-icon><Search /></el-icon></el-button>
        </template>
      </el-input>
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 140px" @change="load(1)">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="query.sort" style="width: 160px" @change="load(1)">
        <el-option label="最新发布" value="latest" />
        <el-option label="价格从低到高" value="price_asc" />
        <el-option label="价格从高到低" value="price_desc" />
        <el-option label="最多浏览" value="hot" />
      </el-select>
    </div>

    <div v-if="list.length" class="goods-grid">
      <el-card v-for="g in list" :key="g.id" class="goods-card" shadow="hover" @click="$router.push(`/goods/${g.id}`)">
        <div class="goods-title">{{ g.title }}</div>
        <div class="goods-desc">{{ g.description }}</div>
        <div class="goods-footer">
          <span class="price"><span class="symbol">¥</span>{{ g.price }}</span>
          <span v-if="g.originalPrice" class="original">原价 ¥{{ g.originalPrice }}</span>
          <span class="views"><el-icon><View /></el-icon> {{ g.viewCount }}</span>
        </div>
        <div class="goods-meta">
          <el-tag size="small" type="info">{{ g.categoryName }}</el-tag>
          <span class="seller">{{ g.sellerNickname }}</span>
          <span class="time">{{ formatTime(g.createdAt) }}</span>
        </div>
      </el-card>
    </div>
    <el-empty v-else description="没有找到相关商品" />

    <div v-if="total > 0" class="pagination">
      <el-pagination background layout="prev, pager, next, total" :total="total"
                     :page-size="query.size" :current-page="query.page"
                     @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getCategories, getGoods } from '../api'
import { formatTime } from '../utils'

const query = reactive({ page: 1, size: 12, keyword: '', categoryId: null, sort: 'latest' })
const categories = ref([])
const list = ref([])
const total = ref(0)

async function load(page) {
  query.page = page
  const data = await getGoods(query)
  list.value = data.records
  total.value = Number(data.total)
}

onMounted(async () => {
  categories.value = await getCategories()
  load(1)
})
</script>

<style scoped>
.banner {
  background: linear-gradient(120deg, #409eff, #36cfc9);
  border-radius: 12px;
  color: #fff;
  padding: 36px 40px;
  margin-bottom: 20px;
}
.banner h1 { font-size: 30px; }
.banner p { margin-top: 8px; opacity: 0.9; }

.search-bar { display: flex; gap: 12px; margin-bottom: 20px; }

.goods-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
@media (max-width: 1000px) {
  .goods-grid { grid-template-columns: repeat(2, 1fr); }
}
.goods-card { cursor: pointer; }
.goods-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.goods-desc {
  color: #909399;
  font-size: 13px;
  height: 40px;
  margin: 8px 0;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.goods-footer { display: flex; align-items: baseline; gap: 10px; margin-bottom: 8px; }
.price { color: #f56c6c; font-size: 20px; font-weight: 700; }
.symbol { font-size: 14px; }
.original { color: #c0c4cc; font-size: 12px; text-decoration: line-through; }
.views { margin-left: auto; color: #909399; font-size: 12px; display: flex; align-items: center; gap: 2px; }
.goods-meta { display: flex; align-items: center; gap: 8px; }
.seller { color: #606266; font-size: 12px; }
.time { margin-left: auto; color: #c0c4cc; font-size: 12px; }

.pagination { display: flex; justify-content: center; margin-top: 24px; }
</style>
