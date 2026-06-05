# 豆图 - 拼豆图纸生成器

一款将用户上传的照片自动转化为拼豆（Perler Bead）像素图纸的 Android 应用。基于 Jetpack Compose 构建，使用 CIEDE2000 色差算法实现精准配色，支持手动编辑、自定义设计和高清导出。

![logo](logo.png)

## 功能特点

### 核心功能

| 功能 | 说明 |
|------|------|
| **智能转换** | 上传照片自动生成拼豆图纸，支持 FIT/FILL/STRETCH 三种缩放模式 |
| **精准配色** | 基于 CIEDE2000 色差算法，使用 Lab 色彩空间进行感知色差匹配 |
| **MARD 色板** | 内置 MARD 漫漫拼豆通用版色板，共 110 种颜色，覆盖 9 大色系 |
| **网格预览** | Canvas 绘制的交互式网格，支持双指缩放/平移，四边坐标标注 |
| **手动编辑** | 预览页面可切换编辑模式，逐格上色，支持色号搜索和色系筛选 |
| **自定义设计** | 空白画布自由创作拼豆图纸，单指绘制 + 双指缩放 |
| **用量统计** | 自动计算每种颜色的豆子数量，支持复制统计文本到剪贴板 |
| **高清导出** | 导出 PNG 图片，内含网格、色号标注、四边坐标和颜色统计表 |
| **我的颜色** | 声明自己拥有的颜色，生成图纸时仅使用这些颜色进行匹配 |
| **本地收藏** | 收藏喜欢的图纸，方便快捷查看 |

### 页面功能

| 页面 | 功能说明 |
|------|----------|
| **首页** | 欢迎卡片、快速操作（相册上传 / 自制设计）、最近作品列表（含预览缩略图） |
| **收藏** | 收藏列表、预览小图、取消收藏 / 删除 |
| **自制** | 自定义图纸列表、预览缩略图、新建尺寸选择、收藏 / 删除 |
| **设置** | 默认尺寸 / 缩放模式、色板品牌显示、我的颜色管理（搜索、色系筛选、基础色锁定） |
| **上传** | 图片选择、预设尺寸（18×18 / 29×29 / 58×29 / 58×58）+ 自定义尺寸滑块、缩放模式 |
| **预览** | Canvas 网格渲染、色号显示开关、编辑模式（颜色选择弹窗）、收藏、图纸信息卡、颜色统计卡 |
| **自定义设计** | 空白画布、颜色选择栏（搜索 + 色系筛选）、双指缩放、单指绘制、命名保存 |
| **导出** | 色号标注开关、导出 PNG、复制统计文本、快捷操作（重新生成 / 返回首页） |

### 设计风格

- **英伦风清新主题**：雾霾蓝（OxfordBlue #4A6FA5）、复古绿（SageGreen #7D9B76）、米白（BackgroundIvory #FFFDF5）、玫瑰粉（RosePink #D4A0A0）
- **Material3 设计**：遵循 Material Design 3 规范，支持 Light/Dark 主题
- **圆角卡片**：16dp 圆角设计，柔和视觉体验
- **渐变按钮**：Oxford / Sage / Sunset 三套渐变色系
- **底部导航栏**：首页、收藏、自制、设置四个主要页面

## 技术栈

| 维度 | 技术选型 | 版本 |
|------|---------|------|
| **语言** | Kotlin | 1.9.0 |
| **UI 框架** | Jetpack Compose (Material3) | BOM 2024.04.01 |
| **导航** | Navigation Compose | 2.7.7 |
| **图片加载** | Coil Compose | 2.6.0 |
| **本地存储** | SharedPreferences + JSON 序列化 | - |
| **图像处理** | Android Bitmap / Canvas API | - |
| **颜色算法** | CIEDE2000 色差算法（自研实现） | - |
| **色彩空间转换** | sRGB → Linear RGB → XYZ (D65) → CIELAB | - |
| **构建工具** | Gradle Kotlin DSL | 8.7 |
| **AGP** | Android Gradle Plugin | 8.5.2 |
| **Compose 编译器** | Kotlin Compose Compiler | 1.5.1 |
| **最低支持** | Android 7.0 (API 24) | - |
| **目标版本** | Android 14 (API 34) | - |

### 架构特点

- **纯 Compose UI**：整个界面层完全使用 Jetpack Compose 构建，无 XML 布局
- **状态本地管理**：使用 `remember` + `mutableStateOf` 管理页面状态，无 ViewModel / StateFlow
- **完全离线**：无网络层，所有数据存储在本地
- **单 Activity 架构**：通过 Navigation Compose 管理 10 条路由

## 架构设计

### 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                        UI Layer (Jetpack Compose)            │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐          │
│  │  首页   │ │  收藏   │ │  自制   │ │  设置   │          │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘          │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐          │
│  │  上传   │ │  预览   │ │  导出   │ │自定义设计│          │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘          │
│  ┌─────────────────────────────────────────────┐           │
│  │  Components: BeadGrid / CuteButton / Card   │           │
│  └─────────────────────────────────────────────┘           │
├─────────────────────────────────────────────────────────────┤
│                     Domain Layer                            │
│  ┌─────────────────────┐ ┌─────────────────────┐           │
│  │   PixelateEngine    │ │   ColorMatcher      │           │
│  │   (像素化引擎)       │ │   (颜色匹配引擎)     │           │
│  └─────────────────────┘ └─────────────────────┘           │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐                      │
│  │ Pattern │ │Palette  │ │BeadColor│                      │
│  └─────────┘ └─────────┘ └─────────┘                      │
├─────────────────────────────────────────────────────────────┤
│                      Data Layer                             │
│  ┌─────────────────────┐ ┌─────────────────────┐           │
│  │   ArtkalPalette     │ │   PatternStorage    │           │
│  │   (110色 MARD 色板)  │ │   (SharedPreferences)│          │
│  └─────────────────────┘ └─────────────────────┘           │
│  ┌─────────────────────┐ ┌─────────────────────┐           │
│  │   PreferenceUtil    │ │   ExportUtil        │           │
│  │   (用户偏好)         │ │   (PNG 导出)         │           │
│  └─────────────────────┘ └─────────────────────┘           │
└─────────────────────────────────────────────────────────────┘
```

### 核心算法

#### 1. 像素化引擎 (PixelateEngine)

将用户上传的照片像素化为目标尺寸（每个像素 = 1 颗豆子）。

**支持三种缩放模式：**
- **FIT（适应）**：保持图片比例，可能留白
- **FILL（填充）**：保持图片比例，居中裁边
- **STRETCH（拉伸）**：强制拉伸至目标尺寸，可能变形

#### 2. 颜色匹配引擎 (ColorMatcher)

将像素网格的 RGB 颜色映射到拼豆色板中的最近色。

**色彩空间转换管线：**
```
sRGB ──(gamma 2.4)──→ Linear RGB ──(D65 矩阵)──→ XYZ ──(ε/κ)──→ CIELAB
```

**颜色匹配策略：**
- 主路径：Lab 空间加权欧氏距离（亮度权重 1.5x），遍历 110 色取最小值
- 完整 CIEDE2000 实现用于高级功能（颜色限制等）
- 支持"我的颜色"过滤：仅在用户拥有的颜色子集中匹配

**CIEDE2000 色差公式（完整实现）：**
```
ΔE₀₀ = √[(ΔL'/kL·SL)² + (ΔC'/kC·SC)² + (ΔH'/kH·SH)² + RT·(ΔC'/kC·SC)·(ΔH'/kH·SH)]
```

包含全部五项修正：亮度修正 (SL)、色度修正 (SC)、色相修正 (SH)、旋转项 (RT)、a* 轴不对称修正 (G 参数)。

## 项目结构

```
build-bean/
├── app/                                          # 主应用模块
│   ├── build.gradle.kts                          # 模块构建脚本
│   └── src/main/
│       ├── AndroidManifest.xml                   # 应用清单
│       ├── java/com/example/bean/
│       │   ├── MainActivity.kt                   # 单 Activity 入口
│       │   ├── BeanApplication.kt                # Application 类
│       │   ├── ui/
│       │   │   ├── theme/                        # 主题系统
│       │   │   │   ├── Color.kt                  # 英伦风色彩定义（含渐变色列表）
│       │   │   │   ├── Theme.kt                  # Material3 主题配置
│       │   │   │   └── Type.kt                   # 字体排版配置
│       │   │   ├── navigation/
│       │   │   │   └── AppNavigation.kt          # 路由 + 底部导航栏（10 条路由）
│       │   │   ├── screens/                      # 页面
│       │   │   │   ├── home/HomeScreen.kt        # 首页
│       │   │   │   ├── favorites/FavoritesScreen.kt  # 收藏
│       │   │   │   ├── custom/
│       │   │   │   │   ├── CustomListScreen.kt   # 自制列表
│       │   │   │   │   └── CustomDesignScreen.kt # 自定义设计（画布 + 绘制）
│       │   │   │   ├── settings/SettingsScreen.kt    # 设置（含颜色管理）
│       │   │   │   ├── upload/UploadScreen.kt    # 上传
│       │   │   │   ├── preview/PreviewScreen.kt  # 预览（生成 + 编辑 + 导出）
│       │   │   │   ├── export/ExportScreen.kt    # 导出
│       │   │   │   └── detail/PatternDetailScreen.kt # 图纸详情
│       │   │   └── components/                   # 可复用 UI 组件
│       │   │       ├── BeadGrid.kt               # Canvas 拼豆网格（四边坐标 + 色号）
│       │   │       ├── CuteButton.kt             # 渐变按钮
│       │   │       ├── CuteCard.kt               # 圆角卡片
│       │   │       ├── GradientBackground.kt     # 渐变背景
│       │   │       ├── LoadingIndicator.kt       # 加载指示器
│       │   │       └── TopAppBar.kt              # 顶部导航栏
│       │   ├── domain/
│       │   │   ├── model/                        # 数据模型
│       │   │   │   ├── BeadColor.kt              # 颜色模型（RGB/HEX/Lab + 转换）
│       │   │   │   ├── Pattern.kt                # 图纸模型 + BoardSize/ScaleMode 枚举
│       │   │   │   └── Palette.kt                # 色板模型
│       │   │   └── engine/                       # 核心算法引擎
│       │   │       ├── PixelateEngine.kt         # 像素化引擎（FIT/FILL/STRETCH）
│       │   │       └── ColorMatcher.kt           # 颜色匹配引擎（CIEDE2000 + 加权距离）
│       │   ├── data/
│       │   │   ├── palette/
│       │   │   │   └── ArtkalPalette.kt          # MARD 色板数据（110 色，9 色系）
│       │   │   └── local/
│       │   │       ├── PatternEntity.kt          # 图纸存储实体
│       │   │       └── PatternStorage.kt         # SharedPreferences + JSON 持久化
│       │   └── util/
│       │       ├── ExportUtil.kt                 # PNG 导出（含网格/色号/坐标/统计）
│       │       ├── ImageUtil.kt                  # 图片加载/缩放/裁剪
│       │       ├── PermissionUtil.kt             # 存储/相机权限管理
│       │       └── PreferenceUtil.kt             # 用户偏好（默认值/拥有颜色）
│       └── res/
│           ├── drawable/                         # 启动图标矢量图
│           ├── mipmap-*/                         # 各分辨率启动图标
│           ├── values/                           # 颜色、主题资源
│           └── xml/                              # 备份规则
├── docs/
│   └── design-feasibility.md                     # 功能设计与可行性分析文档
├── gradle/
│   ├── libs.versions.toml                        # 版本目录
│   └── wrapper/                                  # Gradle Wrapper
├── MARD漫漫拼豆通用色卡.csv                       # 色板数据源（110 色）
├── logo.png                                      # 项目 Logo
├── build.gradle.kts                              # 顶层构建脚本
└── settings.gradle.kts                           # Gradle 设置
```

**源文件统计：** 33 个 Kotlin 源文件

## 技术难点

### 1. CIEDE2000 色差算法自研实现

`ColorMatcher.kt` 中从零实现了完整的 CIEDE2000 色差公式（~80 行），包括 sRGB gamma 校正、D65 光源下的 XYZ 转换、CIELAB 色彩空间映射，以及全部五项修正参数。代码库中 `BeadColor.rgbToLab()` 存在一份相同的实现用于模型层独立转换。

实际匹配采用 **Lab 空间加权欧氏距离**（亮度权重 1.5x）作为主路径，在 110 色遍历中兼顾速度与感知准确性；完整 CIEDE2000 用于颜色限制等高级场景。

### 2. Canvas 网格渲染 + 四边坐标系统

`BeadGrid.kt` 通过 Compose `Canvas` 的 `drawContext.canvas.nativeCanvas` 桥接底层 Android Canvas 进行文本绘制（Compose DrawScope 缺少任意位置的 `drawText`）。每个格子渲染：
- 填充色块（拼豆颜色）
- 可选色号标签（根据亮度自动切换黑/白文字）
- 四边坐标数字（上下为列号，左右为行号）

### 3. 双重手势识别（缩放 + 绘制）

`PreviewScreen.kt` 和 `CustomDesignScreen.kt` 使用 `awaitEachGesture` 实现自定义手势识别器，需区分：
- **双指缩放/平移**：更新 `scale`、`offsetX`、`offsetY`
- **单指点击绘制**（编辑模式）：通过逆坐标变换计算点击的格子位置

关键难点在于单指手势可能是平移的起始或点击的触发。代码通过 `pastTouchSlop` 和 `isZooming` 标志位跟踪手势状态，仅在手势结束且未超过触摸阈值、且未出现第二根手指时才触发绘制回调。

### 4. SharedPreferences 图纸序列化

`PatternStorage.kt` 将所有图纸（网格二维数组、颜色统计、元数据）序列化为 JSON 字符串存储在 SharedPreferences 中。预览缩略图以 PNG 文件存储在 `filesDir/previews/`。采用 `@Volatile` + `synchronized` 单例模式确保线程安全。此方案适用于中小规模图纸集合。

### 5. 高位图导出（内嵌元数据）

`ExportUtil.kt` 的 `createPatternBitmap()` 生成完整的文档级导出图片，动态计算位图尺寸，包含：标题、副标题（尺寸 + 总豆数）、完整网格（色块 + 色号 + 四边坐标）、底部颜色统计表。

### 6. 双重手势系统（缩放 + 绘制）

自定义手势识别器通过 `awaitEachGesture` 区分双指缩放/平移与单指点击绘制。通过 `pastTouchSlop` 和 `isZooming` 标志位精确判断手势意图，避免误触。

## 快速开始

### 环境要求

- **Android Studio** Hedgehog (2023.1.1) 或更高版本
- **JDK** 17
- **Android SDK** 34
- **Gradle** 8.7

### 编译运行

```bash
# 克隆项目
git clone <repository-url>

# 进入项目目录
cd build-bean

# 编译 Debug 版本
./gradlew assembleDebug

# 安装到设备
./gradlew installDebug
```

### 使用 Android Studio

1. 打开 Android Studio
2. 选择 `File → Open`，选择 `build-bean` 目录
3. 等待 Gradle 同步完成
4. 点击运行按钮或按 `Shift + F10`

## 使用说明

### 基本流程

```
┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
│  首页   │ →  │  上传   │ →  │  预览   │ →  │  导出   │ →  │  保存   │
└─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘
     ↓
┌─────────┐    ┌─────────┐
│  收藏   │    │  编辑   │
└─────────┘    └─────────┘
```

### 详细步骤

1. **首页** → 点击 "+" 按钮或"从相册选择"
2. **选择图片** → 从相册选择照片（JPG/PNG/WEBP）
3. **设置参数** → 选择拼豆板尺寸（预设或自定义 5-100）和缩放模式
4. **生成图纸** → 等待算法处理（自动像素化 + 颜色匹配）
5. **预览图纸** → 查看网格和颜色统计，支持：
   - 双指缩放/平移查看细节
   - 色号显示开关
   - 编辑模式（选择颜色逐格修改）
   - 收藏图纸
6. **导出** → 保存高清 PNG（含网格/色号/坐标/统计）或复制统计文本到剪贴板

### 自定义设计

1. 首页 → 点击"自制设计"
2. 选择画布尺寸
3. 使用颜色选择栏（支持搜索和色系筛选）在空白画布上自由绘制
4. 双指缩放查看细节，单指点击/拖动上色
5. 命名并保存

### 设置功能

- **默认尺寸**：设置新图纸的默认拼豆板尺寸
- **默认缩放模式**：设置新图纸的默认缩放模式
- **我的颜色**：管理拥有的拼豆颜色
  - 按色系筛选、搜索色号/名称
  - 24 种基础色始终锁定（不可取消）
  - 快捷操作：全选当前筛选 / 清空（保留基础色）/ 仅基础色

## 色板说明

### MARD 漫漫拼豆通用版

内置 MARD 漫漫拼豆通用版色板，共 **110 种**颜色，按色系组织：

| 色系 | 前缀 | 颜色数量 | 说明 |
|------|------|---------|------|
| 黄橙肤 | A | 16 色 | 米白、奶黄、亮黄、橙色、肤色等 |
| 绿色系 | B | 14 色 | 亮绿、草绿、深绿、薄荷绿等 |
| 蓝色系 | C | 13 色 | 天空蓝、宝蓝、深海蓝、雾霾蓝等 |
| 紫色系 | D | 10 色 | 浅紫、薰衣草、深紫、紫罗兰等 |
| 粉色系 | E | 12 色 | 浅粉、樱花粉、玫红、豆沙粉等 |
| 红色系 | F | 11 色 | 珊瑚红、正红、深红、酒红等 |
| 棕色系 | G | 10 色 | 浅棕、中棕、深棕、咖啡等 |
| 黑白灰 | H | 12 色 | 纯白、浅灰、深灰、纯黑、透明等 |
| 莫兰迪 | M | 10 色 | 莫兰迪粉、灰蓝、灰绿、灰紫等 |

## 预设尺寸

| 尺寸名称 | 宽×高（豆） | 适用场景 |
|----------|------------|----------|
| 小 (S) | 18×18 | 简单图案、钥匙扣 |
| 中 (M) | 29×29 | 一般图案、杯垫 |
| 大 (L) | 58×29 | 横幅图案、装饰画 |
| 超大 (XL) | 58×58 | 复杂图案、大幅作品 |
| 自定义 | 5~100 | 任意尺寸 |

## 核心依赖

```toml
[versions]
agp = "8.5.2"
kotlin = "1.9.0"
compose-bom = "2024.04.01"
navigation-compose = "2.7.7"
coil-compose = "2.6.0"

[libraries]
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation-compose" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil-compose" }
```

## 已知问题

- [ ] 多品牌色板支持（Perler、Hama、三全等）
- [ ] 手动颜色编辑功能优化
- [ ] 分步拼搭视图
- [ ] PDF 文档导出
- [ ] 项目分享功能

## 许可证

本项目仅供学习和个人使用。

## 致谢

- 拼豆手工爱好者社区
- Jetpack Compose 团队
- MARD 漫漫拼豆品牌
- 所有开源贡献者

---

**用心制作每一个图案 🎨**
