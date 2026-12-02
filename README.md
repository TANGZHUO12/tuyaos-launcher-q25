# 涂鸦OS · TuyaOS Launcher (Q25)

为 **Zinwa Q25**（黑莓 Classic 复刻机：720×720 3.5 寸正方形屏 + 实体全键盘，Android 14）量身定制的 macOS 级桌面体验**单 App 启动器**。

一个 APK 集成全部能力：桌面启动器 + 真实文件桌面 + 内置访达文件管理器 + 非全屏 MD / TXT 预览批注编辑器 + 右上角通知中心 + 实时硬件监控顶条。**纯触屏 + 物理键盘设计，零无障碍权限依赖。**

> **仅针对 Q25（720×720 / 208dpi）专项适配。** 如需 P26（1440×1440 + 触控键盘）版本，请见 [tuyaos-launcher-p26](https://github.com/TANGZHUO12/tuyaos-launcher-p26)。

---

## 功能

### 桌面（3.5 寸 720×720 小屏精调）
- **仿 macOS 顶条（42dp）**：涂鸦OS（点击刷新）· 设置 · 切原生 · CPU / GPU / RAM 实时占比 · 4G/5G 信号 · Wi-Fi · 电池百分比 · 时间与通知入口
- **左侧最近访问栏（68dp）**：按最近访问时间倒序实时显示使用过的应用，无数量上限，上下滚动，手指滑过向右放大
- **右侧 Dock 栏（68dp）**：固定应用库 + 访达 + 常用应用（上限可调），手指滑过向左放大
- **真实文件桌面（3 列宽裕网格）**：直接存放真实文件夹与文件（对应 `/storage/emulated/0/TuyaOS/Desktop`，兼容快捷方式），不放应用图标；底部一键 `+ 文件夹` / `+ 文档` / `从访达添加`
- **右上角通知**：macOS 风格横幅，手指右滑直接消除，点击打开对应应用
- **随时一键切回原生安卓桌面**

### 内置工具
- **应用库（4 列宽裕网格）**：全部应用、实体键盘直输搜索、独立分组、长按固定到右侧 Dock
- **内置访达**：34dp 大热区前进 / 后退 / 上级导航键、快捷书签、新建目录/文档、一键 `+桌面` 复制真实文件到桌面及完整文件管理（复制 / 剪切 / 粘贴 / 重命名 / 删除 / 移动到桌面）
- **非全屏 MD / TXT 预览批注编辑器**：点击桌面或访达中的 `.md` / `.txt` 直接弹出非全屏浮窗，不跳转全屏 App；素雅涂鸦顶条 + 随深浅主题切换的纯色无纹理正文区（浅色纯白 / 深色纯净素炭）；支持随处点选修改、快捷 `+批注`、Markdown 排版预览、字号 `A-`/`A+`、多步 `撤回`、显式 `保存` 与未保存三选一关闭确认
- **全系统统一素雅涂鸦风弹窗**

---

## 权限说明（零无障碍依赖）

打开顶条 **设置 → 权限与系统**，按需一键直达系统设置页：
1. **所有文件访问权限**：管理 `/storage/emulated/0/TuyaOS/Desktop` 真实桌面文件及访达全盘目录
2. **使用情况访问权限**：驱动左侧「最近访问」栏实时更新
3. **通知使用权**：在桌面右上角弹出系统通知横幅
4. **设为默认主屏幕**（可选）：按 Home 键直接返回涂鸦OS桌面，顶条随时可一键切回原生桌面

---

## 构建

```bash
# 要求：JDK 17、Android SDK（compileSdk 35）
cp app/local.properties.example app/local.properties   # 填入你的 sdk.dir
cd app && ./gradlew assembleRelease
# 产物：app/app/build/outputs/apk/release/app-release.apk
```

技术栈：Kotlin · Jetpack Compose（BOM 2024.12.01）· AGP 9.4.1 · Gradle 9.8.2 · minSdk 33 / targetSdk 34

---

## 目录结构

```
.
├── app/                    # Android 工程
│   └── app/src/main/java/com/tuyaos/launcher/
│       ├── data/           # 设置、应用、最近访问、真实桌面文件、硬件监控、通知、壁纸
│       ├── permissions/    # 权限巡检与一键跳转
│       └── ui/             # Compose 界面（顶条、Dock、最近访问、桌面、应用库、访达、编辑器、设置、涂鸦弹窗）
├── assets/processed/       # 编译用贴图（壁纸、图标）
├── docs/                   # 项目总览、Q25 硬件档案、开发日志
└── scripts/                # 贴图处理脚本
```

## 文档

- [项目总览](docs/PROJECT_DOC.md)
- [Q25 硬件与系统档案](docs/Q25_HARDWARE_PROFILE.md)
- [开发日志](docs/DEV_LOG.md)

## 素材与许可

壁纸与图标贴图由 LibTV（Seedream 5.5）生成，仅用于本项目。代码采用 **MIT License**。
