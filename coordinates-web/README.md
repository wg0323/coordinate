# coordinates-web

共享单车实时位置监管平台的监控大屏（前端独立工程）。

## 技术栈

| 分类 | 技术 | 版本 |
| ---- | ---- | ---- |
| 框架 | Vue 3 + TypeScript | 3.4.x / 5.4.x |
| 构建 | Vite | 5.2.x |
| 地图 | Leaflet + leaflet-draw + leaflet.heat | 1.9.x |
| 图表 | ECharts | 6.x |
| 请求 | Axios（`src/api/http.ts` 统一封装） | 1.6.x |

## 目录

```text
src/
├── api/          # 接口封装，按业务域分文件
├── components/   # 大屏组件（dashboard/）、轨迹组件（trace/）
├── composables/  # 轮询、ECharts 初始化
├── mock/         # 无后端时的演示数据
├── types/        # 共享类型
├── utils/        # 格式化、热力、抽稀
├── views/        # DashboardView / TraceView
├── mapStore.ts   # Leaflet 地图实例单例
└── main.ts
```

## 开发

```bash
npm install
# 在 .env.local 写入天地图 key（不配置则底图瓦片无法加载）
echo VITE_TIANDITU_KEY=<你的天地图key> > .env.local
npm run dev        # http://localhost:5173，/api 代理到 http://localhost:8080
```

页面路由（hash 切换）：`/#/` 监控大屏，`/#/trace` 轨迹查询。

## 构建与部署

```bash
npm run build      # 先 vue-tsc --noEmit 类型检查，产物输出 dist/
```

`dist/` 为纯静态文件，用 Nginx 托管并把 `/api` 反向代理到后端 8080 端口即可。
