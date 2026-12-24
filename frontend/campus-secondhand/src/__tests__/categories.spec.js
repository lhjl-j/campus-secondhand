import { describe, it, expect } from 'vitest'
import { CATEGORIES, categoryLabel } from '../utils/categories'

describe('categoryLabel', () => {
  it('已知分类 value 返回带 emoji 的中文标签', () => {
    expect(categoryLabel('books')).toContain('教材书籍')
    expect(categoryLabel('electronics')).toContain('电子产品')
    expect(categoryLabel('living')).toContain('生活用品')
    expect(categoryLabel('other')).toContain('其他')
  })

  it('共享分类数组覆盖全部 7 个分类，value 与 label 一一对应', () => {
    expect(CATEGORIES).toHaveLength(7)
    CATEGORIES.forEach((c) => {
      expect(c.value).toBeTruthy()
      expect(c.label).toBeTruthy()
      expect(categoryLabel(c.value)).toBe(c.label)
    })
  })

  it('未知分类 value 回退原值', () => {
    expect(categoryLabel('sports')).toBe('sports')
  })

  it('空值回退到“其他”', () => {
    expect(categoryLabel('')).toContain('其他')
    expect(categoryLabel(null)).toContain('其他')
    expect(categoryLabel(undefined)).toContain('其他')
  })
})
