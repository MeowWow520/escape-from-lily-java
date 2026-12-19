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

### 命令行开发

需要 Bash、Maven 和 JDK 25。打开终端，进入包含当前 `pom.xml` 的项目根目录：

```bash
cd /home/meowwow520/dev/escape-from-lily-java
java -version
mvn -version
```

确认 Java 与 Maven 使用 JDK 25。日常使用以下命令：

```bash
./dev build     # 编译源码、复制项目资源，并生成运行依赖路径
./dev run       # 先编译，成功后启动窗口
./dev clean     # 删除 target 中的构建产物，不删除源码
./dev help      # 查看命令说明
```

`./dev run` 每次都会先编译，编译失败时立即停止，不会启动旧代码。
以后只需保存代码，再执行 `./dev run`。程序参数可以接在 `run` 后面，
例如 `./dev run example` 会让 `Main.main()` 的 `args` 收到 `example`；
当前应用尚未实现命令行参数解析。

脚本会自动切换到其所在的项目根目录，因此也可从其他目录使用绝对路径运行：

```bash
/home/meowwow520/dev/escape-from-lily-java/dev run
```

运行时自动使用以下 JVM 参数：

```text
--enable-native-access=ALL-UNNAMED
--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED
```

如果设置了 `JAVA_HOME`，Maven 和启动脚本都使用该 JDK；否则使用 `PATH`
中的 Java。IDEA 的运行配置不会自动应用到终端，此脚本已包含上述参数。

针对当前机器已观察到的 NVIDIA EGL 崩溃，脚本默认选择
`/usr/share/glvnd/egl_vendor.d/50_mesa.json` 对应的 Mesa EGL。
此选择只影响本次启动的进程，不修改系统配置。若要恢复自动驱动选择：

```bash
EFL_EGL_BACKEND=auto ./dev run
```

如果另一台机器没有该 Mesa 配置文件，也应使用 `auto`。
`libdecor` 装饰插件加载失败的问题仍需单独处理，脚本不会隐藏这条日志。

编译结果在 `target/classes/`；运行依赖仍保存在 Maven 本地仓库，脚本每次
通过 Maven 重新生成 `target/runtime-classpath.txt`，因此修改依赖后不用手工
维护 classpath，也不会混入旧的复制依赖。首次构建可能需要联网下载插件和依赖。
依赖已缓存时，可以使用 `./dev build -o` 离线编译。

此脚本面向本地开发；发布独立安装包或可分发的 JAR，需要另行配置打包流程。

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