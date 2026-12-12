<template>
  <el-table :data="list" stripe>
    <el-table-column prop="orderNo" label="订单号" width="200" />
    <el-table-column prop="goodsTitle" label="商品" min-width="180" show-overflow-tooltip />
    <el-table-column label="价格" width="100">
      <template #default="{ row }"><span style="color: #f56c6c">¥{{ row.price }}</span></template>
    </el-table-column>
    <el-table-column label="对方" width="100">
      <template #default="{ row }">{{ mode === 'buyer' ? row.sellerNickname : row.buyerNickname }}</template>
    </el-table-column>
    <el-table-column label="状态" width="90">
      <template #default="{ row }">
        <el-tag size="small" :type="ORDER_STATUS[row.status].type">{{ ORDER_STATUS[row.status].text }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column label="下单时间" width="150">
      <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
    </el-table-column>
    <el-table-column label="操作" width="200">
      <template #default="{ row }">
        <el-button v-if="mode === 'seller' && row.status === 0" link type="primary" @click="doConfirm(row)">
          确认交易
        </el-button>
        <el-button v-if="mode === 'buyer' && row.status === 1" link type="success" @click="doFinish(row)">
          确认完成
        </el-button>
        <el-button v-if="row.status === 0 || row.status === 1" link type="danger" @click="doCancel(row)">
          取消订单
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</template>

<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelOrder, confirmOrder, finishOrder } from '../api'
import { formatTime, ORDER_STATUS } from '../utils'

const props = defineProps({
  list: { type: Array, default: () => [] },
  mode: { type: String, required: true } // buyer | seller
})
const emit = defineEmits(['refresh'])

async function doCancel(row) {
  await ElMessageBox.confirm('确定取消该订单吗？商品将自动重新上架', '提示', { type: 'warning' })
  await cancelOrder(row.id)
  ElMessage.success('订单已取消，商品已重新上架')
  emit('refresh')
}

async function doConfirm(row) {
  await confirmOrder(row.id)
  ElMessage.success('已确认交易')
  emit('refresh')
}

async function doFinish(row) {
  await finishOrder(row.id)
  ElMessage.success('交易完成')
  emit('refresh')
}
</script>
