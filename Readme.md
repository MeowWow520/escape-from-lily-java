## escape-from-lily

### Muti-Language
[English(US)](Readme.md) | [中文（简体）](docs/Readme_CN.md)

### What's this? and What's this f**king name?

A game? An application? Or a UI pkg? **I don't know**, maybe someday it'll an app for companies to manager their inventory. Let's see where this goes. Then why called this f**king name? **I don't know yet**.

**tips:**

sometimes I use English to modify this repo, but sometimes Chinese are more comfortable for me. so will soon update muti-language translated by ai-agent. for now, mixed with diff language x_x

### Technological Stack
- Coding Language: [java 25.0.5.1 LTS](https://www.oracle.com/java/technologies/downloads/#java25)
- Package Manager: [Maven](https://maven.apache.org/)

### 3rd Party
- Logger: [log4j 2.26.1](https://logging.apache.org/log4j/2.26.x/)
- Render: [lwjgl 3.4.3](https://www.lwjgl.org/)
- Math: [JOML-CI/joml 1.10.9](https://github.com/JOML-CI/JOML)
- Auto-plug: [lombok 1.18.42](https://projectlombok.org/)
- Json: [google/gson 2.15.0](https://github.com/google/gson)

For details to [pom.xml](pom.xml)

### Command-line development

Use Bash, Maven and JDK 25. From the directory containing this `pom.xml`:

```bash
./dev build     # Compile and prepare the runtime classpath
./dev run       # Compile, then open the application
./dev clean     # Remove generated build output
```

`run` stops if compilation fails and forwards extra arguments to `Main`.
The launcher uses `JAVA_HOME/bin/java` when `JAVA_HOME` is set; otherwise it
uses `java` from `PATH`. Check the JDK with `java -version` and `mvn -version`.

For this development machine, the launcher defaults to Mesa EGL to avoid the
observed NVIDIA EGL crash. It also supplies the JDK 25 native-access and LWJGL
memory-backend options. To use automatic EGL vendor discovery:

```bash
EFL_EGL_BACKEND=auto ./dev run
```

This setting affects only the launched process. No system driver configuration
is changed. Dependencies stay in Maven's local repository; the classpath is
regenerated under `target/` for every build. The first build may require network
access. This is a development launcher, not a standalone distribution package.

See [the Chinese CLI guide](docs/Readme_CN.md#命令行开发) for details.

### File Structure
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


## Maintainer
[@MeowWow520](https://meowwow520.moe)

## LICENSE
ALL TNE CODE ARE UNDER GNU GENERAL PUBLIC LICENSE Version 3 (GPL-3)

SOME PACKAGE MAYBE NOT ALLOW THIS LICENSE, UPDATE LATER
