# K-Actor 架构文档

本文档详细说明 K-Actor 框架的架构设计、核心组件和数据流。

## 架构概览

```
┌─────────────────────────────────────────────────────────────────┐
│                        ActorSystem                              │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                    Dispatcher Pool                        │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐       │  │
│  │  │ Dispatcher1 │  │ Dispatcher2 │  │ DispatcherN │       │  │
│  │  │ (Executor1) │  │ (Executor2) │  │ (ExecutorN)│       │  │
│  │  └─────────────┘  └─────────────┘  └─────────────┘       │  │
│  └───────────────────────────────────────────────────────────┘  │
│                              │                                   │
│  ┌───────────────────────────┴───────────────────────────────┐  │
│  │                    Actor Registry                         │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐       │  │
│  │  │  ActorMailbox│  │  ActorMailbox│  │ ActorMailbox│      │  │
│  │  │  (Actor A)   │  │  (Actor B)   │  │  (Actor N)   │      │  │
│  │  └─────────────┘  └─────────────┘  └─────────────┘       │  │
│  └───────────────────────────────────────────────────────────┘  │
│                              │                                   │
│  ┌───────────────────────────┴───────────────────────────────┐  │
│  │                      Scheduler                            │  │
│  │              (ScheduledExecutorService)                   │  │
│  └───────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 核心组件

### 1. ActorSystem

ActorSystem 是框架的入口点，负责：

- 管理 Actor 的创建和销毁
- 管理 Dispatcher 池
- 提供调度器（Scheduler）
- 处理消息路由

**主要接口：**

```java
public interface ActorSystem {
    // 创建 Dispatcher
    void createDispatcher(String dispatcherId, ExecutorService executor);
    
    // 创建 Actor
    ActorRef createRootActor(String dispatcherId, ActorCreator creator);
    ActorRef createChildActor(String dispatcherId, ActorCreator creator, ActorId parent);
    
    // 发送消息
    <T> void tell(ActorId target, ActorMessage<T> message);
    <T> void tellWithHighPriority(ActorId target, ActorMessage<T> message);
    
    // 广播
    <T> void broadcastToChildren(ActorId parent, ActorMessage<T> msg);
    
    // 停止
    void stop(ActorRef actorRef);
    void stop(ActorId actorId);
    void stop();
    
    // 调度器
    ScheduledExecutorService getScheduler();
}
```

### 2. Dispatcher

Dispatcher 负责将消息从 Actor 的邮箱分发到 Actor 进行处理。

- 每个 Dispatcher 绑定一个 ExecutorService
- 同一类型的 Actor 可以共享同一个 Dispatcher
- 实现消息的并发处理

```java
public class Dispatcher {
    private final String dispatcherId;
    private final ExecutorService executor;
    
    // 从邮箱取出消息并分发到 Actor
    public void dispatch(ActorMailbox mailbox);
}
```

### 3. ActorMailbox

ActorMailbox 是 Actor 的消息队列，负责：

- 存储待处理消息（普通队列 + 高优先级队列）
- 保证同一 Actor 的消息顺序
- 支持消息的丢弃策略

```java
public class ActorMailbox {
    private final ActorId actorId;
    private final BlockingQueue<ActorMsg> mailbox;
    private final BlockingQueue<ActorMsg> highPriorityMailbox;
    
    // 接收消息
    public void tell(ActorMessage<?> message);
    public void tellWithHighPriority(ActorMessage<?> message);
    
    // 获取消息
    public ActorMsg poll();
}
```

### 4. Actor

Actor 是核心计算单元，封装状态和行为。

```java
public interface Actor {
    // 生命周期
    void start(ActorContext context) throws ActorException;
    void stop() throws ActorException;
    
    // 消息处理
    <T> boolean onMessage(ActorMessage<T> message);
    
    // 定时器
    void onTimer(String timerId);
    
    // 监督策略
    InitFailureStrategy onInitFailure(int attempt, Throwable t);
    ProcessFailureStrategy onProcessFailure(ActorMsg msg, Throwable t);
    
    // 获取引用
    ActorRef getActorRef();
}
```

---

## 消息模型

### ActorMessage<T>

```java
public class ActorMessage<T> implements ActorMsg {
    private final T body;                    // 消息体（泛型）
    private final Map<String, String> headers;  // 消息头（JSON序列化）
    private final ActorId recipient;          // 接收者（可选）
    private final DeliveryOptions deliveryOptions;  // 投递选项
    private final String msgType;            // 消息类型
}
```

### 消息流

```
发送方                    ActorSystem                    接收方
  │                           │                           │
  │  tell(target, message)   │                           │
  │ ───────────────────────> │                           │
  │                           │                           │
  │                    ┌──────┴──────┐                    │
  │                    │  路由查找    │                    │
  │                    │  target ->  │                    │
  │                    │  ActorMailbox│                   │
  │                    └──────┬──────┘                    │
  │                           │                           │
  │                    ┌──────┴──────┐                    │
  │                    │  放入邮箱   │                    │
  │                    └──────┬──────┘                    │
  │                           │                           │
  │                    ┌──────┴──────┐                    │
  │                    │  Dispatcher │                   │
  │                    │  分发消息    │                   │
  │                    └──────┬──────┘                    │
  │                           │                           │
  │                           │ onMessage(message)        │
  │                           │ ───────────────────────> │
  │                           │                           │
  │                           │     (处理完成)            │
  │                           │ <─────────────────────── │
```

---

## Actor 生命周期

### 启动流程

```
createRootActor()
       │
       ▼
┌──────────────┐
│ 创建 ActorId │
└──────┬───────┘
       │
       ▼
┌──────────────┐
│ 创建 Actor   │
└──────┬───────┘
       │
       ▼
┌──────────────┐
│ 创建 Mailbox │
└──────┬───────┘
       │
       ▼
┌──────────────┐
│ 调用 start() │
└──────┬───────┘
       │
       ▼
┌──────────────┐
│ 注册到系统   │
└──────┬───────┘
       │
       ▼
   返回 ActorRef
```

### 停止流程

```
system.stop(actorRef)
        │
        ▼
┌──────────────────┐
│ 停止所有子 Actor │
└──────┬───────────┘
       │
       ▼
┌──────────────────┐
│ 从注册表移除    │
└──────┬───────────┘
       │
       ▼
┌──────────────────┐
│  清空邮箱        │
└──────┬───────────┘
       │
       ▼
┌──────────────────┐
│  调用 stop()    │
└──────────────────┘
```

---

## 监督与容错

### InitFailureStrategy

处理 Actor 初始化失败：

```java
// 立即重试
InitFailureStrategy.retryImmediately()

// 延迟重试
InitFailureStrategy.retryWithDelay(5000L)  // 延迟5秒

// 停止
InitFailureStrategy.stop()
```

### ProcessFailureStrategy

处理消息处理异常：

```java
// 停止 Actor（通常用于 Error）
ProcessFailureStrategy.stop()

// 恢复处理下一条消息
ProcessFailureStrategy.resume()
```

---

## 线程模型

### Dispatcher 线程池

```
┌────────────────────────────────────────────────────────┐
│                   ExecutorService                      │
│                                                        │
│  ┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐    │
│  │Thread 1│  │Thread 2│  │Thread 3│  │Thread N│    │
│  │  处理   │  │  处理   │  │  处理   │  │  处理   │    │
│  │ Actor A│  │ Actor B│  │ Actor C│  │ Actor D│    │
│  └────────┘  └────────┘  └────────┘  └────────┘    │
└────────────────────────────────────────────────────────┘
```

### 线程安全保证

1. **同一 Actor 的消息顺序**：由 ActorMailbox 的 BlockingQueue 保证
2. **不同 Actor 可以并发处理**：通过独立的 Dispatcher 或共享线程池
3. **Actor 状态隔离**：每个 Actor 有独立的执行上下文

---

## 设计决策

### 1. 无 DI 容器集成

框架仅提供 ActorContext 抽象，不集成任何 DI 容器。优点：

- 保持框架轻量
- 不强制特定依赖注入方案
- 用户可以自由选择 DI 方案

### 2. 无 Pub/Sub 模式

仅支持点对点消息投递。优点：

- 消息路由清晰
- 避免消息风暴
- 简化调试和问题定位

### 3. 无 send/reply 模式

只支持 fire-and-forget 语义。优点：

- 避免回调地狱
- 天然支持异步
- 简化 Actor 状态管理

### 4. 使用 ActorId 作为标识

```java
public interface ActorId {
    String toString();
    boolean equals(Object obj);
    int hashCode();
}
```

提供两种默认实现：
- `StringActorId`：基于字符串的 ID
- `UUIDActorId`：基于 UUID 的 ID

### 5. 消息 Headers 使用 Map<String, String>

- JSON 序列化友好
- 足够灵活以支持元数据
- 避免类型复杂性

---

## 扩展点

### 1. 自定义 ActorContext

用户可以实现 ActorContext 接口提供自定义服务：

```java
public class CustomActorContext implements ActorContext {
    private final MyBusinessService businessService;
    
    @Override
    public <T> T getService(Class<T> serviceClass) {
        if (serviceClass == MyBusinessService.class) {
            return serviceClass.cast(businessService);
        }
        return null;
    }
}
```

### 2. 自定义 ActorId

可以扩展 ActorId 接口实现自定义标识策略：

```java
public class CustomActorId implements ActorId {
    private final String prefix;
    private final UUID uuid;
    
    // 自定义逻辑
}
```

### 3. 自定义 Mailbox 策略

通过 ActorSystemOptions 配置：

```java
ActorSystemOptions options = ActorSystemOptions.builder()
    .mailboxCapacity(100)  // 邮箱容量
    .build();
```

---

## 性能考量

### 1. Dispatcher 分配策略

- I/O 密集型 Actor：使用 cachedThreadPool
- CPU 密集型 Actor：使用 fixedThreadPool
- 关键 Actor：使用独立线程池

### 2. 邮箱容量

- 有界邮箱：防止内存无限增长，支持背压
- 无界邮箱：适合处理速度远大于发送速度的场景

### 3. 消息批处理

同一 Dispatcher 可以批量从邮箱取出消息处理，减少上下文切换。

---

## 未来扩展

### 待实现功能

1. **消息投递确认** - at-least-once 或 exactly-once 语义
2. **可观测性** - 指标采集、链路追踪
3. **持久化** - Actor 状态持久化与恢复
4. **集群支持** - 多进程 Actor 通信

---

## 参考

- [ThingsBoard Actor Model](https://thingsboard.io/docsPE/reference/) - 参考实现
- [Akka Documentation](https://doc.akka.io/docs/akka/current/) - Actor 模型经典参考
- [ Orleans Documentation](https://learn.microsoft.com/en-us/dotnet/orleans/) - 分布式 Actor 模型参考