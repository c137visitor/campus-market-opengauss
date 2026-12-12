<template>
  <el-card class="publish-card">
    <h2 class="head">{{ isEdit ? '编辑商品' : '发布商品' }}</h2>
    <el-form :model="form" label-width="90px" style="max-width: 640px">
      <el-form-item label="标题" required>
        <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="一句话描述你的商品" />
      </el-form-item>
      <el-form-item label="分类" required>
        <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="售价" required>
        <el-input-number v-model="form.price" :min="0" :precision="2" :step="1" style="width: 200px" />
        <span class="unit">元</span>
      </el-form-item>
      <el-form-item label="原价">
        <el-input-number v-model="form.originalPrice" :min="0" :precision="2" :step="1" style="width: 200px" />
        <span class="unit">元（选填）</span>
      </el-form-item>
      <el-form-item label="标签">
        <div class="tags-editor">
          <el-tag v-for="(t, i) in form.tags" :key="i" closable @close="form.tags.splice(i, 1)">{{ t }}</el-tag>
          <el-input v-model="tagInput" size="small" style="width: 120px" placeholder="回车添加"
                    @keyup.enter="addTag" @blur="addTag" />
        </div>
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="6" maxlength="2000" show-word-limit
                  placeholder="新旧程度、入手渠道、转手原因…" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="submit">
          {{ isEdit ? '保存修改' : '发布' }}
        </el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories, getGoodsDetail, publishGoods, updateGoods } from '../api'
import { parseTags } from '../utils'

const route = useRoute()
const router = useRouter()
const categories = ref([])
const tagInput = ref('')
const submitting = ref(false)

const isEdit = computed(() => !!route.query.id)

const form = reactive({
  title: '',
  categoryId: null,
  price: null,
  originalPrice: null,
  tags: [],
  description: ''
})

function addTag() {
  const v = tagInput.value.trim()
  if (v && !form.tags.includes(v)) {
    form.tags.push(v)
  }
  tagInput.value = ''
}

async function submit() {
  if (!form.title.trim()) return ElMessage.warning('请填写标题')
  if (!form.categoryId) return ElMessage.warning('请选择分类')
  if (form.price === null || form.price === undefined) return ElMessage.warning('请填写售价')
  if (form.originalPrice !== null && form.originalPrice !== undefined && form.price > form.originalPrice) {
    return ElMessage.warning('售价不能高于原价')
  }
  submitting.value = true
  try {
    const data = { ...form, originalPrice: form.originalPrice ?? null }
    if (isEdit.value) {
      await updateGoods(route.query.id, data)
      ElMessage.success('修改成功')
    } else {
      await publishGoods(data)
      ElMessage.success('发布成功')
    }
    router.push(isEdit.value ? `/goods/${route.query.id}` : '/profile')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  categories.value = await getCategories()
  if (isEdit.value) {
    const g = await getGoodsDetail(route.query.id)
    form.title = g.title
    form.categoryId = g.categoryId
    form.price = Number(g.price)
    form.originalPrice = g.originalPrice === null || g.originalPrice === undefined ? null : Number(g.originalPrice)
    form.tags = parseTags(g.tags)
    form.description = g.description || ''
  }
})
</script>

<style scoped>
.publish-card { padding: 10px 20px; }
.head { margin-bottom: 20px; }
.unit { margin-left: 10px; color: #909399; font-size: 13px; }
.tags-editor { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
</style>
