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
