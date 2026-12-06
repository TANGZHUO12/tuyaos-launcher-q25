# 涂鸦OS-Q25 · 项目总览

> 为 **Zinwa Q25**（黑莓 Classic 复刻机：720×720 3.5 寸正方形屏 + 实体全键盘，Android 14）定制的 macOS 级桌面单 App 启动器。  
> 应用 ID：`com.tuyaos.launcher`　当前版本：`1.5.0-q25`（versionCode 2）

---

## 架构（纯触屏 · 零无障碍权限）

```
com.tuyaos.launcher
├── data/
│   ├── TuyaSettings              配置（主题、壁纸、Dock、分组、桌面排序）+ 版本化迁移（更新契约）
│   ├── SettingsBackup            设置 + 备忘录的备份导出 / 导入
│   ├── AppRepository             已安装应用扫描、LRU 图标缓存与启动
│   ├── TombstoneRepository       左侧「最近访问」栏（UsageStats + UsageEvents + 启动记录，2 秒轮询）
│   ├── DesktopRepository         真实文件桌面（/storage/emulated/0/TuyaOS/Desktop，U 盘条目，旧目录自动归并）
│   ├── UsbDriveRepository        U 盘即插即用（卷枚举 + 挂载广播 + 轮询）
│   ├── FileTypes                 文件类型 → 打开方式分流（文本 / PDF / 图片 / APK）
│   ├── NotesRepository           内置备忘录（files/Notes/*.txt，原子写）
│   ├── PdfPageRenderer           只读 PDF 渲染（系统 PdfRenderer，单线程 + LRU 位图缓存）
│   ├── ImageLoader               图片解码（系统 ImageDecoder，含缩略图缓存）
│   ├── WallpaperRepository       内置 720×720 点对点涂鸦壁纸 + 自定义壁纸导入
│   ├── SystemStatsMonitor        CPU(8核频率) / GPU(帧耗时估算) / RAM(12GB) / 信号 / 电量
│   └── TuyaNotificationService   通知监听（右上角横幅，右滑消除）
├── permissions/
│   └── PermissionManager         权限巡检与跳转（含 APK 安装开关）、APK 安装、切回原生桌面
└── ui/
    ├── MainActivity              主入口：左「工作生活 + 最近访问」| 中 3 列文件桌面 | 右 Dock；U 盘监听、文件分流、浮窗路由
    └── components/
        ├── TopMenuBar            42dp 顶条（大热区按钮 + 实时监控 + 系统状态）
        ├── LeftSideColumn        左侧 68dp 栏，上下 1:4：上「工作生活」内置应用区，下「最近访问」（手指滑过向右放大）
        ├── LeftDockBar           右侧 68dp「Dock」栏（槽位 ≤48dp 随数量自适应，手指滑过向左放大）
        ├── DesktopCanvas         3 列真实文件桌面（按类型图标 / 缩略图 / U 盘第一格）+ 底部大热区 3 按钮
        ├── AppDrawerOverlay      4 列宽裕应用库 + 独立分组 + 实体键盘搜索
        ├── FinderOverlay         内置访达（两排顶栏、34dp 导航键、U 盘书签、按类型分流、APK 安装）
        ├── NotesOverlay          内置备忘录（列表 / 编辑，自动保存、撤回、删除确认）
        ├── PdfViewerOverlay      只读 PDF 浮窗（分档缩放、翻页、页码）
        ├── ImageViewerOverlay    只读图片浮窗（连续缩放拖动、GIF 播放）
        ├── TextPreviewEditorOverlay 非全屏 MD/TXT 预览批注窗（涂鸦顶条 + 纯色正文 + 撤回/保存/三选一）
        ├── TuyaFloatingWindow    统一浮窗外壳（备忘录 / PDF / 图片共用，Q25 尺寸）
        ├── TuyaSketchDialog      全系统统一素雅涂鸦风弹窗 + 共享胶囊按钮 / 输入弹窗
        ├── NotificationOverlay   右上角触屏通知横幅与通知中心
        └── SettingsOverlay       双页签设置（壁纸与外观含「顶条显示」/ 权限与系统含设备管理器、APK 开关、备份、版本号）
```

---

## 桌面布局

```
┌────────────────────────────── 顶条 42dp ──────────────────────────────┐
│ 工作生活  │                                          │ 应用             │
│ (1 份高)  │                                          │ 访达             │
│  备忘录   │          文件桌面（3 列宽裕网格）          │ ───             │
│──────────│   第 1 格：U 盘（插入时才有）                │ 常用应用 ×4~7   │
│ 最近访问  │   其后：真实文件 / 文件夹，按类型显示图标     │ (背板随数量自适应) │
│ (4 份高)  │   底部：+ 文件夹 / + 文档 / 从访达添加       │                  │
└──────────┴──────────────────────────────────────────┴──────────────────┘
```

- 左栏上:下 ≈ 1:4（`weight(1f)` / `weight(4f)`）。
- 右侧 Dock 的背板只包住内容。槽位上限 48dp；按可用高度反推：`槽位 = min(48dp, (可用高度 − 内边距 − 分隔条 − 间距×槽数) ÷ 槽数)`，所以 4~7 个常用应用都是一列放下、底部不留空（7 个时槽位约 46dp）。
- 桌面排序按条目 id（真实路径）保存；U 盘是动态条目，固定排第一格、不参与排序。

---

## 检查更新（设置 → 权限与系统 最下面）

- 读 COS 上的 `version.json` 比对 `versionCode`，有新版显示说明并下载（带进度），
  校验 SHA-256 后调系统安装器覆盖安装，设置与桌面文件保留。
- 服务器：桶 `tuyaos-update-1443675672`（广州），本机渠道 `apps/tuyaos-q25/`。
- 约束：安装包对象名不能以 `.apk` 结尾（COS 默认域名 `403 DownloadForbidden`），
  用 `.apk.bin` + `application/octet-stream`；`version.json` 设 `no-cache`。
- 发布流程见 skill「腾讯云上传」。

---

## 顶条显示（设置 → 壁纸与外观 → 顶条显示）

- **性能监控**（默认开）：顶条中间的 CPU / GPU / 内存胶囊，点按展开详情。
- **「轻触锁屏」**（默认关）：在性能监控原来的位置显示同款胶囊，**连点两下才锁屏，单点没有反应**（防误触）。
- 两个开关互斥（开一个自动关另一个），也可以都关。锁屏走设备管理器 + `lockNow()`，只申请 `force-lock` 一项权限；未启用时双击直接跳到系统的设备管理器启用页（权限页里也有一行状态入口）。
- 系统的「启用设备管理器」页不能以 `FLAG_ACTIVITY_NEW_TASK` 启动（`DeviceAdminAdd` 会拒绝并自动关闭），代码里这一项单独处理。

---

## 文件点按分流

`FileTypes.kindOf(file)` → `MainActivity.openFile`：

| 类型 | 去向 |
|---|---|
| 目录 | 访达 |
| `txt / md / markdown`（≤ 2MB） | 文本编辑器浮窗；超 2MB 走外部打开 |
| `pdf` | PDF 浮窗（只读） |
| `jpg jpeg png gif webp bmp heic heif avif wbmp` | 图片浮窗（只读） |
| `apk` | 已授权 → 系统安装器；未授权 → 引导弹窗 → 系统页，回来自动继续 |
| 其它 | 系统「打开方式」（FileProvider content URI） |

---

## U 盘即插即用

- 枚举 `StorageManager.storageVolumes` 中「非主存储 + 已挂载」的卷；取不到目录时用 `getExternalFilesDirs()` 反推挂载点。
- 桌面可见时每 1.5 秒轮询一次，并监听 `ACTION_MEDIA_MOUNTED / UNMOUNTED / EJECT / REMOVED / BAD_REMOVAL` 广播即时刷新。
- 读取内容依赖「所有文件访问权限」。访达里正在浏览 U 盘时被拔出，会显示「位置读不到」并可返回。
- FileProvider 额外声明 `<root-path path="storage/">`，用于把 U 盘上的文件交给外部应用。

---

## 更新契约（覆盖安装不丢数据）

与 P26 版同一份约定，代码注释里的同一份说明见 `TuyaSettings` 与 `DesktopRepository` 的类注释：

1. **设置**：SharedPreferences 文件名 `tuyaos_q25_settings_v1` 永不改名（与 P26 的 `tuyaos_settings_v1` 不同，两边数据互不干扰）；已有键名不改、不换类型；新增配置给默认值；删除配置由迁移步骤清理旧键。结构一旦调整，`CURRENT_SCHEMA_VERSION` +1 并在 `runMigrations()` 里补一条转换。
2. **桌面文件**：规范桌面目录固定为 `/storage/emulated/0/TuyaOS/Desktop`；未授权时回退应用私有目录，拿到权限后把私有目录的文件无损并入（同卷优先原子 `renameTo`，否则复制 → 校验 → 删除源），桌面排序与旧快捷方式里的路径一并改写。
3. **备忘录**：`files/Notes/*.txt`，每条一个文件，写入先落临时文件再原子替换。
4. **权限**：系统按包名记录，覆盖安装（同包名同签名）后自动保留；不要改包名 / `applicationId`。
5. **版本号**：`versionCode` 单调递增；版本号显示在 设置 → 权限与系统 的最末尾。
6. **备份**：设置 → 更新与数据 → 导出备份，生成 `TuyaOS/Backup/tuyaos_backup_<时间>.json`（设置 + 备忘录），导入时只写回已知的键、已有的备忘录不覆盖。

Q25 v1.0.0 → v1.5.0 的迁移步骤（schema 1 → 2）对 Q25 是空操作（v1.0.0 没有触控板相关键），只是打上版本标记。

---

## Q25 专项适配要点（对比 P26 版）

| 维度 | P26 (1440×1440 · 4.5寸) | Q25 (720×720 · 3.5寸) |
|---|---|---|
| 交互模式 | 纯触屏 + 实体键盘（P26 v1.5.0 起同样零无障碍） | **纯触屏 + 物理键盘，零无障碍依赖** |
| 顶条高度 | 36dp | **42dp**（放大按钮热区防误触） |
| 左右双栏 | 62dp（槽位 42~48dp） | **68dp（槽位 48dp，Dock 随数量自适应）** |
| 滑过放大 | 无（P26 v1.5.0 起移除） | **保留手指滑过鱼眼放大** |
| 桌面网格 | 4 列（图标 50dp） | **3 列**（图标 58dp，标题 11.5sp） |
| 应用库网格 | 5 列 | **4 列**（图标 46dp，搜索栏 38dp） |
| 访达导航键 | 32dp（单排顶栏） | **34dp（两排顶栏，清晰易点）** |
| 编辑器正文字号 | 13.5sp | **15sp 默认**（浮窗留白更紧凑） |
| 新浮窗字号 | 12~13sp | **13.5~15sp**（共用同一套浮窗外壳） |
| 壁纸分辨率 | 1440×1440 | **720×720 点对点高清 WebP** |
| 设置页签 | 2 页签 | **2 页签**（壁纸与外观 / 权限与系统） |

---

## 已知限制

- 「最近访问」是使用记录而非进程级后台（Android 14 无 Root 限制）。
- U 盘热插拔无法用调试接口模拟，需在真机上实际插拔验证。
- GPU 占用为估算值。
- **v1.5.0 只做了编译验证**：按需求方要求未连 Q25 真机、未跑模拟器，由需求方安装实测；P26 上同源代码已验证的部分见 P26 仓库开发日志。

---

## 相关文档
- [Q25 硬件与系统档案](Q25_HARDWARE_PROFILE.md)
- [开发日志](DEV_LOG.md)
