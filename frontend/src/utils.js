/** 时间格式化: ISO 字符串 -> yyyy-MM-dd HH:mm */
export function formatTime(str) {
  if (!str) return ''
  return str.replace('T', ' ').slice(0, 16)
}

/** 订单状态文案与标签类型 */
export const ORDER_STATUS = [
  { text: '待确认', type: 'warning' },
  { text: '交易中', type: 'primary' },
  { text: '已完成', type: 'success' },
  { text: '已取消', type: 'info' }
]

/** 商品状态文案与标签类型 */
export const GOODS_STATUS = [
  { text: '已下架', type: 'info' },
  { text: '在售', type: 'success' },
  { text: '已售出', type: 'warning' }
]

/** 解析 tags JSON 字符串为数组 */
export function parseTags(str) {
  try {
    const arr = JSON.parse(str || '[]')
    return Array.isArray(arr) ? arr : []
  } catch (e) {
    return []
  }
}
