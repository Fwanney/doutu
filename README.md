# 🫘 拼豆图纸生成器

一款将用户上传的照片自动转化为拼豆（Perler Bead）像素图纸的 Android 应用。

## ✨ 功能特点

### 🎨 核心功能
- **智能转换**：上传照片自动生成拼豆图纸
- **精准配色**：支持 Artkal 品牌色板（50+ 颜色）
- **颜色匹配**：使用 Lab 色彩空间 + 最近色匹配算法
- **网格预览**：实时显示拼豆网格图纸
- **用量统计**：自动计算每种颜色的豆子数量
- **一键导出**：导出高清 PNG 图片或复制统计文本

### 📱 页面功能
- **首页**：查看最近作品、快速创建新图纸
- **收藏**：收藏喜欢的图纸，方便快捷查看
- **设置**：自定义默认参数、查看版本信息
- **上传**：选择图片、设置尺寸和缩放模式
- **预览**：查看生成的图纸、颜色统计
- **导出**：导出 PNG 或复制统计到剪贴板

### 🎀 设计风格
- **英伦风清新主题**：雾霾蓝、复古绿、米白等清新色彩
- **圆角卡片**：16dp 圆角设计
- **底部导航栏**：首页、收藏、设置三个主要页面
- **流畅动画**：平滑的页面切换和交互

## 🛠️ 技术栈

- **语言**：Kotlin
- **UI 框架**：Jetpack Compose
- **架构**：MVVM
- **图片加载**：Coil
- **导航**：Navigation Compose
- **本地存储**：SharedPreferences
- **最低版本**：Android 7.0 (API 24)

## 📁 项目结构

```
com.example.bean/
├── MainActivity.kt                    # 主入口
├── BeanApplication.kt                 # Application
├── ui/
│   ├── theme/                         # 英伦风主题
│   │   ├── Color.kt                   # 清新色彩定义
│   │   ├── Theme.kt                   # 主题配置
│   │   └── Type.kt                    # 字体配置
│   ├── navigation/
│   │   └── AppNavigation.kt           # 底部导航栏 + 路由
│   ├── screens/
│   │   ├── home/HomeScreen.kt         # 首页
│   │   ├── favorites/FavoritesScreen.kt # 收藏
│   │   ├── settings/SettingsScreen.kt # 设置
│   │   ├── upload/UploadScreen.kt     # 图片上传
│   │   ├── preview/PreviewScreen.kt   # 图纸预览
│   │   └── export/ExportScreen.kt     # 导出
│   └── components/
│       ├── BeadGrid.kt                # 拼豆网格（Canvas 绘制）
│       ├── CuteButton.kt              # 渐变按钮
│       ├── CuteCard.kt                # 圆角卡片
│       └── ...
├── domain/
│   ├── model/                         # 数据模型
│   │   ├── BeadColor.kt               # 颜色（RGB/Lab）
│   │   ├── Pattern.kt                 # 图纸
│   │   └── Palette.kt                 # 色板
│   └── engine/
│       ├── PixelateEngine.kt          # 像素化引擎
│       └── ColorMatcher.kt            # 颜色匹配
├── data/
│   ├── palette/ArtkalPalette.kt       # Artkal 色板数据
│   └── local/
│       ├── PatternEntity.kt           # 图纸实体
│       └── PatternStorage.kt          # 本地存储
└── util/
    ├── ExportUtil.kt                  # 导出工具
    └── PreferenceUtil.kt              # 偏好设置
```

## 🚀 快速开始

### 环境要求
- Android Studio Hedgehog 或更高版本
- JDK 17
- Android SDK 34

### 编译运行
```bash
# 克隆项目
git clone <repository-url>

# 打开项目
# 使用 Android Studio 打开 build-bean 目录

# 编译运行
./gradlew assembleDebug
```

## 📝 使用说明

1. **首页** → 点击 "+" 按钮或"从相册选择"
2. **选择图片** → 从相册选择照片
3. **设置参数** → 选择拼豆板尺寸和缩放模式
4. **生成图纸** → 等待算法处理
5. **预览图纸** → 查看网格和颜色统计
6. **导出** → 保存 PNG 或复制统计文本
7. **收藏** → 在预览页面点击 ❤️ 收藏

## 🎯 后续计划

- [ ] 多品牌色板支持（Perler、Hama、三全等）
- [ ] 手动颜色编辑功能
- [ ] 分步拼搭视图
- [ ] PDF 文档导出
- [ ] 项目分享功能
- [ ] 更多像素化算法选项

## 📄 许可证

本项目仅供学习和个人使用。

## 🙏 致谢

- 拼豆手工爱好者社区
- Jetpack Compose 团队
- 所有开源贡献者
