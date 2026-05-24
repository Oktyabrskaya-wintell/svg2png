# CLAUDE.md

此文件为 Claude Code (claude.ai/code) 在此仓库中工作时提供指导。

## 项目概述

SVG2PNG 是一个基于 Maven 的 Java 应用程序，使用 Apache Batik 将 SVG 文件转换为 PNG 格式。支持通过 YAML 配置文件和命令行参数进行配置。

**核心依赖**: Apache Batik 1.17 用于 SVG 渲染和转码。

## 构建和运行

```bash
# 构建项目
mvn clean package

# 使用默认配置运行（从 application.yaml）
java -jar target/svg2png-1.0-SNAPSHOT.jar

# 使用命令行参数运行
java -jar target/svg2png-1.0-SNAPSHOT.jar <输入目录> [输出目录]
```

## 项目结构

```
src/main/java/
├── config/
│   └── ConverterConfig.java      # 配置加载器（YAML → Java 对象）
└── FileTypeConversion/
    └── SVGtoPNG.java             # 主转换器，包含 CLI 入口点
```

```
src/main/resources/
└── application.yaml              # 配置文件
```

## 架构

- **ConverterConfig**: 配置加载器，读取 `application.yaml` 并将配置作为 Java 属性提供。如果文件缺失或无效，则回退到默认值。
- **SVGtoPNG**: 包含 `main()` 的静态入口点，支持 CLI 参数和配置文件两种模式。使用 Apache Batik 的 `PNGTranscoder` 进行转换，当设置了 `width`/`height`/`scale` 提示时，会遵守这些设置。

## 配置

配置从 `application.yaml` 的 `svg.converter` 部分加载：
- `input-directory`: SVG 源文件夹
- `output-directory`: PNG 输出文件夹（null → 与输入相同）
- `recursive`: 处理子目录
- `png-quality`: 0.0-1.0（转码提示）
- `width`/`height`: 输出尺寸（0 → 使用原始 SVG 尺寸）
- `scale`: 乘法缩放因子

提供命令行参数时会覆盖配置文件。
