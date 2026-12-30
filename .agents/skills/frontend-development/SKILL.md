---
name: frontend-development
description: 实现或修改 Vue 管理端与 H5 页面、状态和接口交互；用于前端功能开发。
---

# 前端开发

**触发**：改动 `vue_admin/` 或 `vue_h5/` 的页面、组件、路由、状态、国际化或 API 调用。

**流程**：
1. 确定目标端与现有入口：页面 `src/views/`、接口 `src/api/`、路由和状态；核对服务端路径、返回结构和权限。管理端是 Vue 2 / Element UI，H5 是 Vue 3 / Vant，分别遵循本端写法。
2. 修改最小相关组件及 API 封装；H5 文案核对 `src/plugin/i18n/locales/` 和移动布局，管理端核对权限控制与 `.eslintrc.js`。金额展示确认精度、单位和加载/错误状态。
3. 验证受影响页面与关键交互；管理端可运行 `yarn lint`、`yarn build`，H5 可运行 `yarn build`。有浏览器验证需求时调用 `playwright-validation`。

**验收**：目标端构建/检查结果已记录；接口、权限、状态和用户可见异常路径符合需求，未误改另一前端。
