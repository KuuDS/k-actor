# K-Actor

K-Actor 是一个仅用于单进程内并发任务执行的 Actor 框架（不提供 Pub/Sub 或 send/reply 模式）。

本框架参考 ThingsBoard 3.x 之后版本中自研的 Actor 模型实现思路，但使用独立的数据模型和消息定义，不与 ThingsBoard 耦合。

## 核心特性

- **Actor 抽象**：封装状态与行为的并发单元，通过消息异步交互
- **生命周期管理**：start、stop、onMessage、onTimer 钩子
- **消息模型**：ActorMessage<T> 支持泛型消息体，headers 使用 Map<String, String> 进行 JSON 序列化
- **监督策略**：InitFailureStrategy（重试/延迟重试/停止）和 ProcessFailureStrategy（停止/恢复）
- **线程池分配**：按 Actor 类型分配线程池，同类型 Actor 共享线程池
- **自定义上下文**：框架仅提供 ActorContext 抽象，不集成 DI 容器

## 快速开始

### 环境要求

- JDK 17 或更高版本
- Maven 3.6+

### 构建项目

```bash
mvn clean compile
```

### 运行测试

```bash
mvn test
```

## 基本用法

### 创建 ActorSystem

```java
import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.*;
import java.util.concurrent.Executors;

// 创建系统配置
ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);

// 创建 Actor 系统
DefaultActorSystem system = new DefaultActorSystem(options);

// 创建调度器
system.createDispatcher("my-dispatcher", Executors.newSingleThreadExecutor());
```

### 定义 Actor

```java
import me.kuuds.kactor.core.*;

public class HelloActor extends AbstractActor {
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        System.out.println("Received: " + message.getBody());
        return true;
    }
}
```

### 创建并使用 Actor

```java
// 通过 ActorCreator 创建 Actor
ActorCreator creator = new ActorCreator() {
    @Override
    public ActorId createActorId() {
        return new StringActorId("hello-actor");
    }

    @Override
    public Actor createActor() {
        return new HelloActor();
    }
};

// 创建根 Actor
ActorRef actorRef = system.createRootActor("my-dispatcher", creator);

// 发送消息
actorRef.tell(ActorMessage.<String>builder()
    .body("Hello, World!")
    .build());
```

## 文档

- [使用指南](docs/usage-guide.md) - 详细的 API 使用说明和示例
- [架构文档](docs/architecture.md) - 框架架构设计和核心概念
- [需求文档](docs/actor-framework-requirements.md) - 项目需求说明

## 示例代码

示例代码位于 `src/main/java/me/kuuds/kactor/examples/` 目录：

- `HelloWorldActor` - 简单的 Hello World 示例
- `CounterActor` - 带状态的计数器 Actor 示例
- `TimerExample` - 定时器/调度示例

## 核心 API

| 接口/类 | 说明 |
|---------|------|
| Actor | Actor 核心接口，定义生命周期和消息处理 |
| ActorRef | Actor 引用，用于发送消息 |
| ActorId | Actor 唯一标识 |
| ActorContext | Actor 上下文，提供调度器、日志和服务获取 |
| ActorSystem | Actor 系统入口，管理 Actor 生命周期 |
| ActorMessage<T> | 消息容器，包含 body、headers、deliveryOptions |
| InitFailureStrategy | 初始化失败策略（重试/延迟重试/停止） |
| ProcessFailureStrategy | 消息处理失败策略（停止/恢复） |

## 约束与原则

1. **无 Pub/Sub**：不提供发布/订阅模式
2. **无 send/reply**：不提供请求-响应模式，仅支持 fire-and-forget
3. **无 DI 容器**：框架不集成依赖注入容器
4. **无 Codec SPI**：不提供消息编解码扩展点

## 许可证

Apache License 2.0