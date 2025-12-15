# easy-ai-4j

[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)]()
[![Java](https://img.shields.io/badge/Java-17+-orange.svg)]()

English | [中文](#项目简介)

## ✨ Project Introduction

`easy-ai-4j` is a lightweight, extensible Spring Boot Starter based on **Spring AI**. Its core goal is: **to allow your Spring Boot applications to switch and use different AI large model services as easily and non-invasively as switching database drivers.**

Have you ever been troubled by:
*   Choosing between OpenAI or domestic large models for your project?
*   Rewriting API calling code every time you switch models?
*   The prospect of significant refactoring if private deployment (e.g., Ollama) is needed in the future?

`easy-ai-4j` was born for this. Through a unified `EasyAiClient` interface and simple configuration, it decouples your business logic from the underlying complex AI model APIs, achieving **"write once, run anywhere."**

## 🚀 Core Features

*   **🔄 Unified Interface**: Provides a consistent `EasyAiClient` supporting both synchronous and streaming conversations, shielding differences in underlying models.
*   **🎯 Configuration-Driven**: Seamlessly switch between models like OpenAI and Volcano Ark by simply changing the `platform` configuration in `application.yml`, with **zero changes to business code**.
*   **🏗️ Out-of-the-Box**: Based on Spring Boot auto-configuration. Just inject it with `@Autowired` after introducing the Starter.
*   **🛡️ Production-Ready**: Built-in comprehensive configuration validation and exception handling mechanisms, with optional dependencies to avoid JAR conflicts.
*   **🔌 Open Architecture**: Modular design with clear adapter interfaces for easily extending support to any new model.

## 📦 Quick Start
### 1. Import jar to local Maven repository.
```shell
mvn install:install-file -Dfile=【JAR file path】-DgroupId=com.gitee.lishier -DartifactId=easyai
spring-boot-starter -Dversion=【version】 -Dpacking=jar -DgeneratePom=true
```

### 2. Add Dependency

Introduce `easyai-spring-boot-starter` into your Spring Boot project:

```xml
<dependency>
    <groupId>com.gitee.lishier</groupId>
    <artifactId>easyai-spring-boot-starter</artifactId>
    <version>1.1.1</version>
</dependency>
```
## 3. Configure Model Keys
Choose and configure a platform in application.yml:

```yaml
# Scenario 1: Using OpenAI or any API-compatible model (e.g., DeepSeek, Tongyi Qianwen compatible mode)
easy-ai:
  platform: OPENAI
  openai:
    api-key: your-api-key-here
    base-url: https://api.openai.com/v1 # Replaceable with: https://api.deepseek.com or https://dashscope.aliyuncs.com/compatible-mode/v1
    model: gpt-3.5-turbo # or deepseek-chat, qwen-max, etc.

# Scenario 2: Using Volcano Ark (domestic direct connection, low latency)
easy-ai:
  platform: VOLCANO_ARK
  volcano-ark:
    api-key: your-api-key-here
    base-url: https://ark.cn-beijing.volces.com/api/v3/chat/completions
    model: doubao-1-5-pro-32k-250115
```
## 4. Inject and Use
Directly inject and call EasyAiClient in your Service or Controller:
```java
import com.gitee.lishier_shier.easyai.client.EasyAiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class DemoController {

    private final EasyAiClient easyAiClient;

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        // Synchronous call
        return easyAiClient.chat(message);
    }

    @GetMapping("/chat/stream")
    public Flux<String> chatStream(@RequestParam String message) {
        // Streaming call (suitable for Server-Sent Events)
        return easyAiClient.chatStream(message);
    }
}
```
## 🧩 Currently Supported Platforms
| Platform       | Config Value `platform:`       | Features       | Status       |
|----------------|----------------|----------------|----------------|
|OpenAI & Compatible APIs       | `OPENAI`         | Supports all services compatible with the OpenAI API format (e.g., DeepSeek, Tongyi Qianwen compatible mode, etc.)    | ✅ Stable Support      |
| Volcano Ark       | `VOLCANO_ARK`       | 	Native integration, domestic direct connection, low latency     | ✅ Stable Support      |
| Ollama| `OLLAMA`         | Local private deployment, fully offline operation         | 🚧 Under Development (v1.2.0)         |
## 🗺️ Future Roadmap
We have a clear evolution path and invite the community to participate:

- Short-term (v1.2.0): Integrate Ollama to provide pure local, offline operation capability.

- Medium-term: Deepen the domestic model ecosystem, providing deep adapters for models requiring native integration (e.g., Baidu Wenxin Yiyan).

- Long-term: Move beyond basic dialogue towards advanced application scenarios like RAG (Retrieval-Augmented Generation) and Agents, aiming to become a true "AI Empowerment Middleware."

## 🤝 Contributing
We firmly believe that the stage where a project "just works but has limitless imagination" is the best time for developers to join.

1. Feedback: If you encounter any issues or have new requirements while using it, please feel free to raise them in Issues.

2. Code Contribution: The project adopts a clear modular design. If you are interested in integrating new models (e.g., Ollama, Wenxin Yiyan, etc.), welcome to Fork the project and submit a Pull Request.

3. Sharing and Promotion: If this project helps you, please give it a Star ⭐. It's the greatest encouragement for us!
## 📄 License
   This project is open-sourced under the Apache License 2.0.
## 💼 Commercial Support
This project adheres to an open-source core, aiming to serve the broad developer community. Simultaneously, we also provide for enterprises or teams in need:

- Enterprise-level technical support

- Private deployment solutions

- Custom feature development

For related needs, please contact the project maintainer via Gitee private message or Issue.
> Refocus developers' energy on solving business problems with AI, rather than repeatedly learning how to connect to AI.

# 项目简介
`easy-ai-4j` 是一个基于 **Spring AI** 的轻量级、可扩展的 Spring Boot Starter。它的核心目标是：**让你的 Spring Boot 应用，能够像切换数据库驱动一样，轻松、无侵入地切换和使用不同的 AI 大模型服务。**

你是否也曾纠结于：

* 为项目选择 OpenAI 还是国产大模型？

* 每次切换模型都要重写一遍 API 调用代码？

* 未来若需要私有化部署（如 Ollama），又得进行大量改造？

`easy-ai-4j` 正是为此而生。它通过统一的 `EasyAiClient` 接口和简单的配置，将你的业务代码与底层复杂的 AI 模型 API 解耦，实现 **“一次编码，随处运行”**。

## 🚀 核心特性
*   **🔄 统一接口**：提供一致的 `EasyAiClient`，支持同步和流式对话，屏蔽底层模型差异。

*   **🎯 配置驱动**：只需在 `application.yml` 中修改 `platform` 配置，即可在 OpenAI、火山方舟等模型间无缝切换，**业务代码零改动**。

*   **🏗️ 开箱即用**：基于 Spring Boot 自动配置，引入 Starter 后通过 `@Autowired` 即可注入使用。

*   **🛡️ 生产就绪**：内置完善的配置校验与异常处理机制，并提供可选依赖，避免 Jar 冲突。

*   **🔌 开放架构**：模块化设计，提供清晰的适配器接口，轻松扩展支持任何新模型。

## 📦 快速开始
### 1. 导入jar包到本地maven仓库
```shell
mvn install:install-file -Dfile=【jar包路径】-DgroupId=com.gitee.lishier -DartifactId=easyai
spring-boot-starter -Dversion=【版本号】 -Dpacking=jar -DgeneratePom=true
```
### 2. 添加依赖
   在您的 Spring Boot 项目中引入 easyai-spring-boot-starter：

```xml
<dependency>
<groupId>com.gitee.lishier</groupId>
<artifactId>easyai-spring-boot-starter</artifactId>
<version>1.1.1</version>
</dependency>
```
### 3. 配置模型密钥
   在 application.yml 中，选择并配置一个平台：

```yaml
# 场景一：使用 OpenAI 或任何兼容其API的模型（如 DeepSeek、通义千问兼容模式）
easy-ai:
platform: OPENAI
openai:
api-key: your-api-key-here
base-url: https://api.openai.com/v1 # 可替换为：https://api.deepseek.com 或 https://dashscope.aliyuncs.com/compatible-mode/v1
model: gpt-3.5-turbo # 或 deepseek-chat, qwen-max 等

# 场景二：使用火山方舟（国内直连，低延迟）
easy-ai:
platform: VOLCANO_ARK
volcano-ark:
api-key: your-api-key-here
base-url: https://ark.cn-beijing.volces.com/api/v3/chat/completions
model: doubao-1-5-pro-32k-250115
```
### 4. 注入并使用
   在您的 Service 或 Controller 中，直接注入 EasyAiClient 并调用：

```java
import com.gitee.lishier_shier.easyai.client.EasyAiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class DemoController {

    private final EasyAiClient easyAiClient;

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        // 同步调用
        return easyAiClient.chat(message);
    }

    @GetMapping("/chat/stream")
    public Flux<String> chatStream(@RequestParam String message) {
        // 流式调用 (适用于 Server-Sent Events)
        return easyAiClient.chatStream(message);
    }
}
```
## 🧩 已支持的平台
| 平台       | 配置值 `platform:`       | 特性       | 状态       |
|----------------|----------------|----------------|----------------|
|OpenAI 及兼容API      | `OPENAI`         | 支持所有兼容 OpenAI API 格式的服务（如 DeepSeek, 通义千问兼容模式 等）    | ✅ 稳定支持      |
| 火山方舟      | `VOLCANO_ARK`       | 	原生集成，国内直连，低延迟     | ✅ 稳定支持    |
| Ollama| `OLLAMA`         | 本地私有化部署，完全离线运行         | 🚧 开发中 (v1.2.0)         |
	
## 🗺️ 未来规划
我们有着清晰的演进路线，并邀请社区共同参与：

- 近期 (v1.2.0)：集成 Ollama，提供纯本地、离线运行能力。

- 中期：深化国产模型生态，为需要原生集成的模型（如百度文心一言）提供深度适配器。

- 长期：超越基础对话，向 RAG（检索增强生成）、智能体（Agent） 等高级应用场景迈进，目标是成为一个真正的“AI赋能中间件”。

## 🤝 参与贡献
我们坚信，一个项目在 “刚能跑起来，但想象力无限” 的阶段，是最适合开发者加入的时机。

1. 使用反馈：如果您在使用中遇到任何问题或有新的需求，欢迎在 Issues 中提出。

2. 贡献代码：项目采用清晰的模块化设计。如果您对集成新模型（如 Ollama、文心一言等）感兴趣，欢迎 Fork 项目并提交 Pull Request。

3. 分享宣传：如果这个项目对您有帮助，请不吝 Star ⭐，这是对我们最大的鼓励！

## 📄 许可证
本项目基于 Apache License 2.0 开源协议。

## 💼 商业支持
本项目坚持开源核心，旨在服务广大开发者社区。同时，我们也为有需要的企业或团队提供：

- 企业级技术支持

- 私有化部署方案

- 定制功能开发

如有相关需求，请通过 Gitee 私信或 Issue 联系项目维护者。

> 让开发者的精力，重新聚焦于用 AI 解决业务问题，而不是反复学习如何连接 AI。