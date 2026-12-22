## escape-from-lily

### Languages

[English (US)](Readme.md) | [中文（简体）](docs/Readme_CN.md)

### What is this? And what is this name supposed to mean?

A game? An application? Or a UI library? **I don't know.** Maybe one day it will become an application that helps companies manage their inventory. Let's see where this goes. As for the name, **I don't know yet either.**

**A quick note:**

Sometimes I maintain this repository in English, but Chinese is more comfortable for me at other times.
I plan to use AI agents to translate and update the multilingual documentation.

For now, you'll find a mix of languages here x_x

### Technology Stack

- Programming language: [Java 25.0.5.1 LTS](https://www.oracle.com/java/technologies/downloads/#java25)
- Package management and build tool: [Maven](https://maven.apache.org/)

### Third-party Libraries

- Logging: [Log4j 2.26.1](https://logging.apache.org/log4j/2.26.x/)
- Graphics rendering: [LWJGL 3.4.3](https://www.lwjgl.org/)
- Mathematics: [JOML-CI/JOML 1.10.9](https://github.com/JOML-CI/JOML)
- Code generation: [Lombok 1.18.42](https://projectlombok.org/)
- JSON parsing: [Google/Gson 2.15.0](https://github.com/google/gson)

See [pom.xml](pom.xml) for dependency and configuration details.

### File Structure

```text
.
├── docs
│   ├── Contribute.md
│   └── Readme_CN.md
├── src
│   ├── main
│   │   ├── java/moe/meowwow520/efl
│   │   │   ├── base
│   │   │   │   ├── BaseObject.java
│   │   │   │   ├── Capabilities.java
│   │   │   │   └── UIBase.java
│   │   │   ├── core
│   │   │   │   ├── ApplicationContext.java
│   │   │   │   ├── ApplicationManager.java
│   │   │   │   ├── FrameClock.java
│   │   │   │   └── Scene.java
│   │   │   ├── graphics
│   │   │   │   ├── common
│   │   │   │   │   ├── Color.java
│   │   │   │   │   ├── Gradient.java
│   │   │   │   │   ├── Rect.java
│   │   │   │   │   ├── StrokeStyle.java
│   │   │   │   │   └── Transform.java
│   │   │   │   ├── debug
│   │   │   │   │   └── DebugRenderer.java
│   │   │   │   ├── effect
│   │   │   │   │   ├── BloomEffect.java
│   │   │   │   │   ├── BlurEffect.java
│   │   │   │   │   ├── PostProcessor.java
│   │   │   │   │   └── ShadowEffect.java
│   │   │   │   ├── image
│   │   │   │   │   ├── ImageRenderer.java
│   │   │   │   │   ├── Texture.java
│   │   │   │   │   ├── TextureManager.java
│   │   │   │   │   └── TextureRegion.java
│   │   │   │   ├── nanovg
│   │   │   │   │   ├── NanoVGContext.java
│   │   │   │   │   └── NanoVGRenderer.java
│   │   │   │   ├── particle
│   │   │   │   │   ├── Particle.java
│   │   │   │   │   ├── ParticleEmitter.java
│   │   │   │   │   └── ParticleRenderer.java
│   │   │   │   ├── shader
│   │   │   │   │   ├── Shader.java
│   │   │   │   │   ├── ShaderManager.java
│   │   │   │   │   └── ShaderProgram.java
│   │   │   │   ├── sprite
│   │   │   │   │   ├── Animation.java
│   │   │   │   │   ├── Sprite.java
│   │   │   │   │   ├── SpriteRenderer.java
│   │   │   │   │   └── SpriteSheet.java
│   │   │   │   ├── text
│   │   │   │   │   ├── FontManager.java
│   │   │   │   │   ├── TextLayout.java
│   │   │   │   │   ├── TextMetrics.java
│   │   │   │   │   ├── TextRenderer.java
│   │   │   │   │   └── TextStyle.java
│   │   │   │   └── Renderer.java
│   │   │   ├── ui
│   │   │   │   └── Button.java
│   │   │   ├── utils
│   │   │   │   ├── JsonUtil.java
│   │   │   │   └── MathUtil.java
│   │   │   ├── window
│   │   │   │   ├── config
│   │   │   │   │   ├── FramebufferConfig.java
│   │   │   │   │   ├── OpenGLContextConfig.java
│   │   │   │   │   └── WindowConfig.java
│   │   │   │   ├── context
│   │   │   │   │   └── OpenGLContext.java
│   │   │   │   ├── enums
│   │   │   │   │   ├── OpenGLProfile.java
│   │   │   │   │   └── WindowMode.java
│   │   │   │   ├── GlfwRuntime.java
│   │   │   │   ├── Window.java
│   │   │   │   └── WindowState.java
│   │   │   └── Main.java
│   │   └── resources
│   │       ├── jsons
│   │       │   └── WindowConfig.json
│   │       └── log4j2.xml
│   └── test/java/moe/meowwow520/efl
│       └── ContextRegression.java
├── .gitignore
├── dev
├── pom.xml
└── Readme.md
```

## Development Documentation

See [Contribute.md](docs/Contribute.md) for the basic introduction.

## Maintainer

[@MeowWow520](https://meowwow520.moe)

## License

All code in this project is licensed under the GNU General Public License, version 3 (GPL-3).

Some third-party libraries may not be covered by this license. Details will be updated later.
