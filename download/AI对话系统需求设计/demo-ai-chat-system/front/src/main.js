/**
 * Vue应用入口 - 创建并挂载Vue实例
 * 引入Element Plus组件库和全局路由
 */
import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)
/* 注册Element Plus组件库 */
app.use(ElementPlus)
/* 注册路由 */
app.use(router)
app.mount('#app')
