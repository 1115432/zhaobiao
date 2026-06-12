# [资料]版本管理页面回滚BUG修复测试报告[业务]

## 测试对象
版本管理页面及协同编辑页面

## 测试时间
2026-06-12

## 原始BUG
1. 版本编号混乱有重名
2. 回滚后协同编辑页面内容不显示

## BUG根因
1. 版本号用currentVersion+1计算，回滚后重复
2. ensureHtmlFormat方法未定义导致内容为undefined

## 修复方案
1. 后端改用MAX(version_no)+1确保版本号单调递增
2. 前端添加ensureHtmlFormat方法，纯文本转HTML适配Quill

## 修复文件
- BidDocVersionMapper.java/xml：新增selectMaxVersionNo
- DocVersionServiceImpl.java：rollbackVersion用MAX+1
- CollabEditServiceImpl.java：saveDocument用MAX+1
- version/index.vue：新增对比按钮、清空数据、错误处理
- edit/index.vue：添加ensureHtmlFormat方法

## 测试结果
- 版本号递增无重复：通过
- 版本回滚功能：通过
- 协同编辑内容显示：通过
- 回滚弹窗关闭：通过
- 版本对比入口：通过

## 结论
核心BUG已全部修复
