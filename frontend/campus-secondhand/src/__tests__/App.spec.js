import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import App from '../App.vue'

describe('App', () => {
  it('挂载成功并渲染路由出口', () => {
    const wrapper = mount(App, {
      global: {
        stubs: { 'router-view': true }
      }
    })
    expect(wrapper.exists()).toBe(true)
    expect(wrapper.find('router-view-stub').exists()).toBe(true)
  })
})
