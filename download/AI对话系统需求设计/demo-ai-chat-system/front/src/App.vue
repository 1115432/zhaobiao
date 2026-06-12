<!--
  App.vue - 根组件
  全局样式定义 + 路由视图容器 + Toast通知
-->
<template>
  <div class="layout">
    <!-- 左侧导航侧边栏 -->
    <AppSidebar />
    <!-- 右侧主内容区 -->
    <main class="main">
      <router-view />
    </main>
  </div>
  <!-- Toast通知容器 -->
  <ToastContainer />
</template>

<script setup>
import AppSidebar from '@/components/layout/AppSidebar.vue'
import ToastContainer from '@/components/common/ToastContainer.vue'
</script>

<style>
/* ── 全局CSS变量 ── */
:root {
  --bg: #f4f7fb;
  --panel: #fff;
  --line: #e2e8f0;
  --text: #0f172a;
  --muted: #64748b;
  --blue: #2563eb;
  --blue-light: #eff6ff;
  --blue-border: #bfdbfe;
  --green: #059669;
  --green-light: #ecfdf5;
  --green-border: #bbf7d0;
  --danger: #dc2626;
  --violet: #7c3aed;
  --violet-light: #f5f3ff;
  --violet-border: #ddd6fe;
  --amber: #d97706;
  --amber-light: #fffbeb;
  --amber-border: #fde68a;
  --radius: 14px;
  --sidebar-w: 260px;
}

* { box-sizing: border-box; margin: 0; padding: 0; }
html, body { height: 100%; font-family: "Microsoft YaHei","PingFang SC",-apple-system,sans-serif; background: var(--bg); color: var(--text); font-size: 14px; line-height: 1.6; }
button, input, textarea, select { font: inherit; }
button { cursor: pointer; border: none; }
#app { height: 100%; }

/* ── 整体布局 ── */
.layout { display: flex; height: 100%; }
.main { flex: 1; display: flex; flex-direction: column; min-width: 0; }

/* ── 通用按钮样式 ── */
.btn { padding: 8px 16px; border-radius: 12px; font-size: 13px; font-weight: 600; transition: all .15s; }
.btn-primary-blue { background: var(--blue); color: #fff; }
.btn-primary-blue:hover { background: #1d4ed8; }
.btn-primary-green { background: var(--green); color: #fff; }
.btn-primary-green:hover { background: #047857; }
.btn-primary-violet { background: var(--violet); color: #fff; }
.btn-primary-violet:hover { background: #6d28d9; }
.btn-primary-amber { background: var(--amber); color: #fff; }
.btn-primary-amber:hover { background: #b45309; }
.btn-secondary { background: var(--blue-light); color: var(--blue); }
.btn-secondary:hover { background: #dbeafe; }
.btn-danger { background: #fef2f2; color: var(--danger); }
.btn-danger:hover { background: #fee2e2; }

/* ── 通用弹窗样式 ── */
.modal-mask { position: fixed; inset: 0; background: rgba(15,23,42,.4); display: flex; align-items: center; justify-content: center; z-index: 1000; animation: fadeUp .2s; }
@keyframes fadeUp { from { opacity: 0; transform: translateY(8px); } to { opacity: 1; transform: translateY(0); } }
.modal { background: #fff; border-radius: 18px; box-shadow: 0 20px 60px rgba(15,23,42,.2); width: 520px; max-height: 85vh; display: flex; flex-direction: column; overflow: hidden; }
.modal-header { padding: 16px 20px; border-bottom: 1px solid var(--line); display: flex; align-items: center; justify-content: space-between; }
.modal-header h3 { font-size: 15px; display: flex; align-items: center; gap: 8px; }
.modal-body { padding: 20px; overflow-y: auto; flex: 1; }
.modal-footer { padding: 14px 20px; border-top: 1px solid var(--line); display: flex; justify-content: flex-end; gap: 8px; }

/* ── 表单通用 ── */
.form-group { margin-bottom: 16px; }
.form-group label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 6px; color: #334155; }
.form-group input, .form-group select, .form-group textarea { width: 100%; padding: 8px 12px; border: 1px solid var(--line); border-radius: 10px; font-size: 13px; outline: none; background: #fff; }
.form-group input:focus, .form-group select:focus, .form-group textarea:focus { border-color: #8bb2ff; box-shadow: 0 0 0 3px rgba(37,99,235,.1); }
.form-group textarea { resize: vertical; min-height: 100px; }
.form-hint { font-size: 11px; color: var(--muted); margin-top: 4px; }
.form-row { display: flex; gap: 12px; }
.form-row .form-group { flex: 1; }

/* ── 模型标签 ── */
.model-tag { display: inline-block; padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 600; }
.tag-deepseek { background: #dbeafe; color: #1e40af; }
.tag-glm { background: #d1fae5; color: #065f46; }
.tag-kimi { background: #ede9fe; color: #5b21b6; }
.tag-blue { background: #dbeafe; color: #1e40af; }
.tag-green { background: #d1fae5; color: #065f46; }
.tag-violet { background: #ede9fe; color: #5b21b6; }
.tag-high { background: #fef2f2; color: var(--danger); }
.tag-medium { background: var(--amber-light); color: var(--amber); }
.tag-low { background: #f1f5f9; color: var(--muted); }
.tag-enabled { background: var(--green-light); color: var(--green); }
.tag-disabled { background: #f1f5f9; color: var(--muted); }

/* ── 启用/禁用开关 ── */
.toggle-switch { position: relative; width: 40px; height: 22px; cursor: pointer; display: inline-block; }
.toggle-switch input { display: none; }
.toggle-slider { position: absolute; inset: 0; background: #cbd5e1; border-radius: 11px; transition: background .2s; }
.toggle-slider::before { content: ''; position: absolute; width: 18px; height: 18px; border-radius: 50%; background: #fff; top: 2px; left: 2px; transition: transform .2s; }
.toggle-switch input:checked + .toggle-slider { background: var(--green); }
.toggle-switch input:checked + .toggle-slider::before { transform: translateX(18px); }

/* ── 操作按钮 ── */
.action-btns { display: flex; gap: 4px; }
.action-btn { width: 28px; height: 28px; border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 13px; background: transparent; color: var(--muted); transition: all .15s; }
.action-btn:hover { background: #f1f5f9; color: var(--text); }
.action-btn.danger:hover { background: #fef2f2; color: var(--danger); }

/* ── 搜索输入框 ── */
.search-input { flex: 1; min-width: 200px; max-width: 320px; padding: 8px 14px; border: 1px solid var(--line); border-radius: 10px; font-size: 13px; outline: none; background: #fff; }
.search-input:focus { border-color: #8bb2ff; box-shadow: 0 0 0 3px rgba(37,99,235,.1); }

/* ── 隐藏类 ── */
.hidden { display: none !important; }
</style>
