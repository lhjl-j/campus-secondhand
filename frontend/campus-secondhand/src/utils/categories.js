// 平台商品分类：value 与后端 products.category 一致，label 用于前端展示
export const CATEGORIES = [
  { value: 'books', label: '📚 教材书籍' },
  { value: 'electronics', label: '📱 电子产品' },
  { value: 'transport', label: '🚴 出行工具' },
  { value: 'gaming', label: '🎮 游戏数码' },
  { value: 'clothing', label: '👕 服饰穿搭' },
  { value: 'living', label: '🏠 生活用品' },
  { value: 'other', label: '📦 其他' },
]

// value → 中文展示名；未知值回退到原值或“其他”
export function categoryLabel(value) {
  const hit = CATEGORIES.find((c) => c.value === value)
  if (hit) return hit.label
  return value || '📦 其他'
}

export default { CATEGORIES, categoryLabel }
