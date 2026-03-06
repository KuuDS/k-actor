# K-Actor 使用指南

本文档详细介绍 K-Actor 框架的核心 API 使用方法，包含从基础概念到高级特性的完整示例。

## 目录

1. [核心概念](#核心概念)
2. [Actor 系统初始化](#actor-系统初始化)
3. [创建 Actor](#创建-actor)
4. [发送消息](#发送消息)
5. [Actor 生命周期](#actor-生命周期)
6. [定时器与调度](#定时器与调度)
7. [监督策略](#监督策略)
8. [父子 Actor 关系](#父子-actor-关系)
9. [自定义 ActorContext](#自定义-actorcontext)

---

## 核心概念

### Actor 模型

Actor 是封装状态和行为的并发计算单元。Actor 之间通过异步消息进行通信，不共享内存，每个 Actor 有自己的邮箱（mailbox）处理消息。

### 核心组件

| 组件 | 说明 |
|------|------|
| Actor | 接口，定义生命周期和消息处理方法 |
| ActorRef | Actor 的引用，用于发送消息，不暴露 Actor 实例 |
| ActorId | Actor 的唯一标识 |
| ActorContext | Actor 运行时上下文，提供调度器、日志、服务访问 |
| ActorSystem | Actor 系统入口，管理所有 Actor |
| ActorMessage<T> | 消息容器，支持泛型消息体 |

---

## Actor 系统初始化

### 基本初始化

```java
import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.*;
import java.util.concurrent.Executors;

// 1. 创建系统配置
// 参数说明：mailbox 容量, scheduler 线程数, 重试次数
ActorSystemOptions options = new ActorSystemOptions(20, 4, 3);

// 2. 创建 Actor 系统
DefaultActorSystem system = new DefaultActorSystem(options);

// 3. 创建 Dispatcher（调度器）
// 每个 Actor 类型可以分配独立的 Dispatcher
system.createDispatcher("default-dispatcher", Executors.newSingleThreadExecutor());

// 4. 启动系统（如需要）
system.start();
```

### 完整初始化示例

```java
// 创建带自定义配置的 Actor 系统
ActorSystemOptions options = ActorSystemOptions.builder()
    .mailboxCapacity(100)
    .schedulerPoolSize(4)
    .maxRetries(3)
    .build();

DefaultActorSystem system = new DefaultActorSystem(options);

// 创建多个 Dispatcher 支持不同 Actor 类型
system.createDispatcher("io-dispatcher", Executors.newCachedThreadPool());
system.createDispatcher("compute-dispatcher", Executors.newFixedThreadPool(4));
system.createDispatcher("timer-dispatcher", Executors.newScheduledThreadPool(2));
```

---

## 创建 Actor

### 使用 AbstractActor

AbstractActor 提供了默认实现，简化 Actor 创建：

```java
import me.kuuds.kactor.core.*;

public class MyActor extends AbstractActor {
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        // 处理接收到的消息
        System.out.println("Received: " + message.getBody());
        return true;
    }
}
```

### 实现完整 Actor 接口

```java
import me.kuuds.kactor.core.*;

public class CustomActor implements Actor {
    
    private ActorRef actorRef;
    private ActorContext context;
    
    @Override
    public void start(ActorContext context) throws ActorException {
        this.context = context;
        this.actorRef = context.getActorRef();
        System.out.println("Actor started: " + actorRef.getActorId());
    }
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        // 消息处理逻辑
        return true;
    }
    
    @Override
    public void stop() throws ActorException {
        System.out.println("Actor stopped");
    }
    
    @Override
    public ActorRef getActorRef() {
        return actorRef;
    }
}
```

### 通过 ActorCreator 创建

```java
// 创建 Actor Creator
ActorCreator creator = new ActorCreator() {
    @Override
    public ActorId createActorId() {
        return new StringActorId("my-unique-actor-id");
    }
    
    @Override
    public Actor createActor() {
        return new MyActor();
    }
};

// 创建根 Actor（无父 Actor）
ActorRef actorRef = system.createRootActor("default-dispatcher", creator);
```

### 使用 Lambda 简化

```java
ActorRef actorRef = system.createRootActor("default-dispatcher", new ActorCreator() {
    @Override
    public ActorId createActorId() {
        return new StringActorId("hello-actor");
    }
    
    @Override
    public Actor createActor() {
        return new AbstractActor() {
            @Override
            public <T> boolean onMessage(ActorMessage<T> message) {
                System.out.println("Hello: " + message.getBody());
                return true;
            }
        };
    }
});
```

---

## 发送消息

### 基本消息发送

```java
// 简单消息
actorRef.tell(ActorMessage.<String>builder()
    .body("Hello, World!")
    .build());
```

### 带 Headers 的消息

```java
import java.util.HashMap;
import java.util.Map;

// 创建 headers
Map<String, String> headers = new HashMap<>();
headers.put("correlation-id", "msg-123");
headers.put("timestamp", String.valueOf(System.currentTimeMillis()));

// 发送带 headers 的消息
actorRef.tell(ActorMessage.<String>builder()
    .body("Message with headers")
    .headers(headers)
    .build());
```

### 高优先级消息

```java
// 高优先级消息会优先处理
actorRef.tellWithHighPriority(ActorMessage.<String>builder()
    .body("Urgent message")
    .build());
```

### Actor 间通信

```java
// Actor1 收到消息后转发给 Actor2
public class ForwardingActor extends AbstractActor {
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        // 获取 ActorSystem（通过 context）
        ActorSystem system = ...; // 需要通过自定义 context 传入或使用全局单例
        
        ActorId targetId = new StringActorId("target-actor");
        system.tell(targetId, ActorMessage.<T>builder()
            .body(message.getBody())
            .headers(message.getHeaders())
            .build());
        return true;
    }
}
```

### 通过 ActorId 发送

```java
// 直接通过 ActorSystem 发送
ActorId actorId = new StringActorId("target-actor");
system.tell(actorId, ActorMessage.<String>builder()
    .body("Direct send")
    .build());
```

---

## Actor 生命周期

### 生命周期钩子

```java
public class LifecycleActor extends AbstractActor {
    
    private ActorContext context;
    
    @Override
    public void start(ActorContext context) throws ActorException {
        this.context = context;
        // 初始化资源
        context.getLogger().info("Actor starting...");
        
        // 可以在这里启动定时器
        context.getScheduler().schedule(() -> {
            context.getActorRef().tell(ActorMessage.<Void>builder()
                .body(null)
                .deliveryOptions(new DeliveryOptions(-1, 0, "tick"))
                .build());
        }, 1, TimeUnit.SECONDS);
    }
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        // 处理消息
        return true;
    }
    
    @Override
    public void onTimer(String timerId) {
        // 处理定时器回调
        context.getLogger().info("Timer fired: " + timerId);
    }
    
    @Override
    public void stop() throws ActorException {
        // 清理资源
        context.getLogger().info("Actor stopping...");
    }
}
```

### 生命周期顺序

1. `start(ActorContext)` - Actor 启动时调用
2. `onMessage(ActorMessage)` - 每次收到消息时调用
3. `onTimer(String)` - 定时器触发时调用
4. `stop()` - Actor 停止时调用

### 停止 Actor

```java
// 通过 ActorRef 停止
system.stop(actorRef);

// 通过 ActorId 停止
system.stop(actorId);

// 停止整个系统
system.stop();
```

---

## 定时器与调度

### 使用 Scheduler

```java
public class TimerActor extends AbstractActor {
    
    @Override
    public void start(ActorContext context) throws ActorException {
        super.start(context);
        
        // 延迟 1 秒执行
        context.getScheduler().schedule(() -> {
            context.getActorRef().tell(ActorMessage.<Void>builder()
                .body(null)
                .deliveryOptions(new DeliveryOptions(-1, 0, "delayed-task"))
                .build());
        }, 1, TimeUnit.SECONDS);
        
        // 每 5 秒执行一次
        context.getScheduler().scheduleAtFixedRate(() -> {
            context.getActorRef().tell(ActorMessage.<Void>builder()
                .body(null)
                .deliveryOptions(new DeliveryOptions(-1, 0, "periodic-task"))
                .build());
        }, 0, 5, TimeUnit.SECONDS);
    }
    
    @Override
    public void onTimer(String timerId) {
        System.out.println("Timer triggered: " + timerId);
    }
}
```

### 使用 DeliveryOptions 指定 timerId

```java
// 创建带 timerId 的 DeliveryOptions
DeliveryOptions options = new DeliveryOptions(
    -1,                    // 超时时间（-1 表示无超时）
    0,                     // 优先级
    "my-timer-id"          // timer 标识
);

ActorMessage<Void> message = ActorMessage.<Void>builder()
    .body(null)
    .deliveryOptions(options)
    .build();

// 发送给自己
context.getActorRef().tell(message);
```

---

## 监督策略

### InitFailureStrategy

处理 Actor 初始化失败：

```java
public class ResilientActor extends AbstractActor {
    
    @Override
    public void start(ActorContext context) throws ActorException {
        super.start(context);
        // 初始化可能失败的操作
    }
    
    @Override
    public InitFailureStrategy onInitFailure(int attempt, Throwable t) {
        // 第 1 次重试：立即重试
        if (attempt == 1) {
            return InitFailureStrategy.retryImmediately();
        }
        // 第 2-3 次：延迟重试（5秒、10秒）
        else if (attempt <= 3) {
            return InitFailureStrategy.retryWithDelay(5000L * attempt);
        }
        // 超过 3 次：停止 Actor
        return InitFailureStrategy.stop();
    }
}
```

**可用策略：**
- `retryImmediately()` - 立即重试
- `retryWithDelay(ms)` - 延迟指定毫秒后重试
- `stop()` - 停止 Actor

### ProcessFailureStrategy

处理消息处理失败：

```java
public class FaultTolerantActor extends AbstractActor {
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        // 消息处理逻辑
        return true;
    }
    
    @Override
    public ProcessFailureStrategy onProcessFailure(ActorMsg msg, Throwable t) {
        // Error 类型：停止 Actor
        if (t instanceof Error) {
            return ProcessFailureStrategy.stop();
        }
        // 其他异常：恢复继续处理下一条消息
        return ProcessFailureStrategy.resume();
    }
}
```

**可用策略：**
- `stop()` - 停止 Actor
- `resume()` - 恢复处理下一条消息

---

## 父子 Actor 关系

### 创建子 Actor

```java
public class ParentActor extends AbstractActor {
    
    private ActorRef childRef;
    
    @Override
    public void start(ActorContext context) throws ActorException {
        super.start(context);
        
        // 创建子 Actor
        ActorCreator childCreator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("child-actor");
            }
            
            @Override
            public Actor createActor() {
                return new ChildActor();
            }
        };
        
        childRef = system.createChildActor("default-dispatcher", childCreator, context.getActorRef().getActorId());
    }
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        // 向子 Actor 转发消息
        childRef.tell(ActorMessage.<T>builder()
            .body(message.getBody())
            .headers(message.getHeaders())
            .build());
        return true;
    }
}
```

### 广播消息给子 Actor

```java
// 向指定父 Actor 的所有子 Actor 广播消息
system.broadcastToChildren(parentActorId, ActorMessage.<String>builder()
    .body("Broadcast message")
    .build());

// 向子 Actor 发送高优先级广播
system.broadcastToChildren(parentActorId, ActorMessage.<String>builder()
    .body("High priority broadcast")
    .build(), true);
```

### 过滤子 Actor

```java
// 只向满足条件的子 Actor 发送消息
system.broadcastToChildren(parentActorId, 
    childId -> childId.toString().startsWith("worker-"),
    ActorMessage.<String>builder()
        .body("Filtered broadcast")
        .build());
```

---

## 自定义 ActorContext

### 基本自定义 Context

```java
import me.kuuds.kactor.core.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;

public class CustomActorContext implements ActorContext {
    
    private final ActorRef actorRef;
    private final ScheduledExecutorService scheduler;
    private final Logger logger;
    private final MyService myService;
    
    public CustomActorContext(ActorRef actorRef, MyService myService) {
        this.actorRef = actorRef;
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.logger = LoggerFactory.getLogger(actorRef.getActorId().toString());
        this.myService = myService;
    }
    
    @Override
    public ActorRef getActorRef() {
        return actorRef;
    }
    
    @Override
    public ScheduledExecutorService getScheduler() {
        return scheduler;
    }
    
    @Override
    public Logger getLogger() {
        return logger;
    }
    
    @Override
    public <T> T getService(Class<T> serviceClass) {
        if (serviceClass == MyService.class) {
            return serviceClass.cast(myService);
        }
        return null;
    }
}

// 自定义服务
public class MyService {
    public void doSomething() {
        // 业务逻辑
    }
}
```

### 使用自定义 Context

```java
MyService myService = new MyService();
ActorRef actorRef = ...;

CustomActorContext context = new CustomActorContext(actorRef, myService);

// 在 Actor 中使用
public class ServiceUsingActor extends AbstractActor {
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        // 获取自定义服务
        MyService service = context.getService(MyService.class);
        if (service != null) {
            service.doSomething();
        }
        return true;
    }
}
```

---

## 完整示例

### 完整示例：订单处理 Actor

```java
import me.kuuds.kactor.core.*;
import me.kuuds.kactor.system.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderProcessingExample {
    
    public static void main(String[] args) throws InterruptedException {
        // 初始化系统
        ActorSystemOptions options = new ActorSystemOptions(100, 4, 3);
        DefaultActorSystem system = new DefaultActorSystem(options);
        system.createDispatcher("order-dispatcher", Executors.newCachedThreadPool());
        
        // 创建订单处理 Actor
        ActorCreator orderActorCreator = new ActorCreator() {
            @Override
            public ActorId createActorId() {
                return new StringActorId("order-processor");
            }
            
            @Override
            public Actor createActor() {
                return new OrderProcessorActor();
            }
        };
        
        ActorRef orderActor = system.createRootActor("order-dispatcher", orderActorCreator);
        
        // 发送订单消息
        for (int i = 0; i < 10; i++) {
            final int orderId = i;
            orderActor.tell(ActorMessage.<String>builder()
                .body("Order-" + orderId)
                .headers(java.util.Collections.singletonMap("type", "create"))
                .build());
        }
        
        // 等待处理完成
        Thread.sleep(2000);
        
        // 停止系统
        system.stop();
    }
}

// 订单处理 Actor
class OrderProcessorActor extends AbstractActor {
    
    private final AtomicInteger count = new AtomicInteger(0);
    
    @Override
    public void start(ActorContext context) throws ActorException {
        super.start(context);
        context.getLogger().info("Order processor started");
    }
    
    @Override
    public <T> boolean onMessage(ActorMessage<T> message) {
        String orderId = (String) message.getBody();
        int processed = count.incrementAndGet();
        
        context.getLogger().info("Processing order: {}, total: {}", orderId, processed);
        
        // 可以在这里调用业务服务
        // MyOrderService service = context.getService(MyOrderService.class);
        
        return true;
    }
    
    @Override
    public void stop() throws ActorException {
        context.getLogger().info("Order processor stopped, processed {} orders", count.get());
    }
}
```

---

## 常见问题

### Q: 如何获取 ActorSystem 实例？

A: 目前框架不提供全局单例。建议通过依赖注入或单例模式在自定义 ActorContext 中传递 ActorSystem 实例。

### Q: Actor 消息处理是同步还是异步？

A: Actor 消息处理是异步的。消息投递到邮箱后，由 Dispatcher 从邮箱取出并分发到 Actor 处理。

### Q: 如何实现请求-响应模式？

A: 框架不提供直接的请求-响应模式。如需实现，需要在消息 headers 中携带回调地址或 correlationId，由接收方在处理完成后主动发送响应消息。

### Q: 消息顺序如何保证？

A: 同一 Actor 的消息顺序由其邮箱保证。先投递的消息会先被处理。

### Q: 如何处理 Actor 之间的共享状态？

A: 不推荐在 Actor 之间共享状态。推荐每个 Actor 管理自己的状态，通过消息传递进行协作。