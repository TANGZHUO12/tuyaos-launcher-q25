# 涂鸦OS-Q25 · 项目总览

> 为 **Zinwa Q25**（黑莓 Classic 复刻机：720×720 3.5 寸正方形屏 + 实体全键盘，Android 14）定制的 macOS 级桌面单 App 启动器。  
> 应用 ID：`com.tuyaos.launcher`　当前版本：`1.0.0-q25`

---

## 架构（纯触屏 · 零无障碍权限）

```
com.tuyaos.launcher
├── data/
│   ├── TuyaSettings              配置（深浅主题、壁纸、右侧 Dock、独立应用分组、桌面顺序与快捷方式）
│   ├── AppRepository             已安装应用扫描、LRU 图标缓存与启动
│   ├── TombstoneRepository       左侧「最近访问」栏（UsageStats + UsageEvents + 启动记录，2 秒轮询）
│   ├── DesktopRepository         真实文件桌面（/storage/emulated/0/TuyaOS/Desktop，复制/移动/新建文档）
│   ├── WallpaperRepository       内置 720×720 点对点涂鸦壁纸 + 自定义壁纸导入
│   ├── SystemStatsMonitor        CPU(8核频率) / GPU(帧耗时估算) / RAM(12GB) / 信号 / 电量
│   └── TuyaNotificationService   通知监听（右上角横幅，右滑消除）
├── permissions/
│   └── PermissionManager         5 项轻量权限巡检与跳转（无无障碍、无悬浮窗）
└── ui/
    ├── MainActivity              主入口：左最近访问 | 中 3 列文件桌面 | 右 Dock + 浮窗路由
    └── components/
        ├── TopMenuBar            42dp 顶条（大热区按钮 + 实时监控 + 系统状态）
        ├── RightTombstoneBar     左侧 68dp「最近访问」栏（48dp 图标，手指滑过向右放大）
        ├── LeftDockBar           右侧 68dp「Dock」栏（48dp 图标，手指滑过向左放大）
        ├── DesktopCanvas         3 列真实文件桌面 + 底部大热区 3 按钮
        ├── AppDrawerOverlay      4 列宽裕应用库 + 独立分组 + 实体键盘搜索
        ├── FinderOverlay         内置访达（34dp 导航键 + 一键 +桌面真实复制 + 完整文件操作）
        ├── TextPreviewEditorOverlay 非全屏 MD/TXT 预览批注窗（涂鸦顶条 + 纯色正文 + 撤回/保存/三选一）
        ├── TuyaSketchDialog      全系统统一素雅涂鸦风弹窗
        ├── NotificationOverlay   右上角触屏通知横幅与通知中心
        └── SettingsOverlay       精简双页签设置（壁纸与外观 / 权限与系统）
```

---

## Q25 专项适配要点（对比 P26 版）

| 维度 | P26 (1440×1440 · 4.5寸) | Q25 (720×720 · 3.5寸) |
|---|---|---|
| 交互模式 | 触控键盘光标引擎 + 双击空格（需无障碍） | **纯触屏 + 物理键盘，零无障碍依赖** |
| 顶条高度 | 36dp | **42dp**（放大按钮热区防误触） |
| 左右双栏 | 62dp（槽位 42~44dp） | **68dp（槽位 48dp）** |
| 桌面网格 | 4 列 | **3 列**（图标 58dp，标题 11.5sp） |
| 应用库网格 | 5 列 | **4 列**（图标 46dp，搜索栏 38dp） |
| 访达导航键 | 26dp | **34dp**（两排顶栏，清晰易点） |
| 编辑器正文字号 | 13.5sp | **15sp 默认**（浮窗更大留白更紧凑） |
| 壁纸分辨率 | 1440×1440 | **720×720 点对点高清 WebP**（更锐利更省内存） |
| 设置页签 | 3 页签（含触控与双击空格） | **2 页签**（壁纸与外观 / 权限与系统） |

---

## 相关文档
- [Q25 硬件与系统档案](Q25_HARDWARE_PROFILE.md)
- [开发日志](DEV_LOG.md)
