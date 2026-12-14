## escape-from-lily

### 多语言支持

[English (US)](../Readme.md) | [中文（简体）](Readme_CN.md)

### 这是什么？还有，这是什么鬼名字？

一个游戏？一个应用程序？还是一个 UI 库？**我不知道**，也许有一天它会成为一个帮助企业管理库存的应用程序。所以，让我们慢慢探索吧。至于为什么叫这个鬼名字？**我暂时也不知道。**

**小提示：**

有时候我会使用英语维护这个仓库，但有时候中文对我来说更加顺手。
所以之后会通过 AI Agent 翻译并更新多语言文档。

目前嘛，各种语言混着用 x_x

### 技术栈

- 编程语言：[Java 25.0.5.1 LTS](https://www.oracle.com/java/technologies/downloads/#java25)
- 包管理与构建工具：[Maven](https://maven.apache.org/)

### 第三方库

- 日志系统：[Log4j 2.26.1](https://logging.apache.org/log4j/2.26.x/)
- 图形渲染：[LWJGL 3.4.3](https://www.lwjgl.org/)
- 数学运算：[JOML-CI/JOML 1.10.9](https://github.com/JOML-CI/JOML)
- 代码自动生成：[Lombok 1.18.42](https://projectlombok.org/)
- JSON 解析：[Google/Gson 2.15.0](https://github.com/google/gson)

更多依赖及配置信息请参阅 [pom.xml](../pom.xml)。

### 文件结构

```
.
└── main.java.moe.meowwow520
    └── efl
        ├── base
        │   ├── Capabilities.java
        │   ├── Object.java
        │   └── UIBase.java
        ├── core
        │   ├── ApplicationConfig.java
        │   ├── ApplicationContext.java
        │   ├── ApplicationLoop.java
        │   └── ApplicationManager.java
        ├── graphics
        │   ├── NanoVGRenderer.java
        │   └── Renderer.java
        ├── Main.java
        ├── ui
        │   └── Button.java
        ├── utils
        │   └── JsonReaderUtil.java
        └── window
            ├── Window.java
            └── WindowManager.java
```

## 维护者

[@MeowWow520](https://meowwow520.moe)

## 开源许可证

本项目的所有代码均采用 GNU 通用公共许可证第 3 版（GPL-3）。

部分第三方库可能不适用于该许可证，相关内容将在后续更新。