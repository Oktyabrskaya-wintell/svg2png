<<<<<<< HEAD
# SVG to PNG Converter

一个将 SVG 文件转换为 PNG 格式的 Java 应用程序。

## 功能特性

- 支持批量转换 SVG 文件为 PNG
- 支持递归处理子目录
- 可配置输出尺寸和质量
- 通过 YAML 或命令行参数配置

## 构建和运行

```bash
# 构建项目
mvn clean package

# 使用默认配置运行
java -jar target/svg2png-1.0-SNAPSHOT.jar

# 使用命令行参数运行
java -jar target/svg2png-1.0-SNAPSHOT.jar <输入目录> [输出目录]
```

## 配置

编辑 `src/main/resources/application.yaml` 配置转换参数：

```yaml
svg:
  converter:
    input-directory: ./svgs          # SVG 文件目录
    output-directory: ./pngs         # PNG 输出目录
    recursive: true                  # 是否递归处理子目录
    png-quality: 1.0                 # PNG 质量 (0.0-1.0)
    width: 2048                      # 输出宽度（像素）
    height: 2048                     # 输出高度（像素）
    scale: 1.0                       # 缩放比例
```

## 技术栈

- Java 11
- Maven
- Apache Batik
- SnakeYAML

## 项目结构

```
src/main/java/
├── config/
│   └── ConverterConfig.java      # 配置加载器
└── FileTypeConversion/
    └── SVGtoPNG.java             # 主转换器
```

## 依赖

- `batik-anim` - Apache Batik 动画支持
- `batik-transcoder` - SVG 转 PNG 等格式
- `batik-codec` - 图像编解码支持
- `snakeyaml` - YAML 配置解析

## 项目说明

批量转换svg文件为png文件
