# K-Actor 项目需求文档（草案）

状态：草案（等待补充与确认）
更新时间：2025-09-12

— 本文严格依据需求描述整理，不擅自扩展实现细节；对不明确之处已列为“待澄清项”。 —


## 1. 背景与目标
- 目标：实现一个仅用于单进程内并发任务执行的 Actor 框架。
- 参考：执行逻辑参考 ThingsBoard 3.x 之后版本中自研的 Actor 模型实现思路，但不直接复用/耦合其数据模型或消息定义。
- 消息模型：仅支持进程内 Actor 之间的消息投递；不提供 Pub/Sub、send/reply 模式；headers 使用 Map<String, String> 并以 JSON 进行序列化；保留 DeliveryOptions 扩展点。
- 上下文：框架不集成 DI/容器；仅提供 ActorContext 抽象/基类，具体上下文由使用者自定义实现。


## 2. 范围
- 包含：
  - Actor 抽象与生命周期管理（创建、启动、停止、重启）。
  - Actor 执行模型（邮箱/队列、并发调度、背压/限流策略——具体策略**待澄清**）。
  - 本地进程内通信的消息模型与路由机制。
  - 消息 API（ActorMessage、DeliveryOptions）；不包含编解码 SPI。
  - 可插拔的 ActorContext 扩展机制，允许注入/获取 Service 能力。
- 不包含（当前阶段）：
  - 完整业务领域模型与具体 Service 实现（仅提供接口/扩展点）。
  - 第三方消息总线或存储中间件的具体运维方案。


## 3. 约束与原则
1) 执行逻辑参考 ThingsBoard 3.x 之后自研 Actor：
   - 借鉴其层次化 Actor 管理、邮箱模型、调度/隔离、监督/容错思想；
   - 不复制 TB 的具体数据结构/消息类；
   - 不强制绑定 TB 的模块边界或命名约定。

2) 不能耦合 TB 定义的 data 或 message：
   - 所有公共 API 与内部实现均使用自定义且与 TB 脱钩的类型与命名；
   - 如需适配 TB，应通过独立适配层（可选扩展），而非核心框架直接依赖。

3) 消息模型与头部/序列化：
   - ActorMessage 接口仅包含：headers（Map<String, String>）、body；可选 recipient/address，用于进程内寻址；不包含 reply/replyTo/sender 等字段；
   - headers 采用 JSON 进行序列化；
   - 保留 DeliveryOptions 扩展点（如超时、优先级等）；不提供 Codec 扩展。

4) 自定义增强 Actor 上下文：
   - 框架仅提供 ActorContext 抽象/基类；ActorContext 应在 Actor 实例化时创建并传入；
   - 不集成任何 DI 容器；如需获取通用 Service，由使用者在自定义 Context 中提供；是否提供辅助的 ServiceRegistry 作为可选工具。


## 4. 核心需求
- Actor 抽象
  - ActorId：封装为接口的唯一标识；默认提供基于 UUID 与 String 的实现。
  - ActorRef：用于投递消息与地址化，不直接暴露 Actor 实例。
  - Actor：
    - 生命周期钩子：start、stop、onMessage、onTimer；onTimer 通过延迟发送 actor#tellSelf 实现。
    - 邮箱策略：有界/无界、优先级、丢弃/阻塞策略。
    - 并发模型：支持为不同类型的 Actor 指定线程池；同类型 Actor 共享同一线程池；同一 Actor 的消息处理顺序通过其邮箱保证。

- 调度与路由
  - 本地调度器：将消息从邮箱投递到 Actor 的 onMessage，保证同一 Actor 的处理顺序性（或可配置）。
  - 路由：
    - 进程内：基于 ActorRef/ActorId 的查找与投递；

- 消息模型
  - ActorMessage<T>：
    - body: T
    - headers: Map<String, String>（使用 JSON 序列化）
    - recipient: ActorId 或逻辑地址
    - deliveryOptions: 预留（如超时、优先级等，具体语义**待澄清**）
  - 不提供：Pub/Sub、request-response（send/reply）、Codec 扩展


- 上下文与服务获取
  - ActorContext：
    - 获取自身 ActorRef、Scheduler/Timers、Logger；
    - 获取用户在自定义 Context 中提供的通用 CRUD/业务服务（无内置 DI/容器集成）；
    - 获取持久化/缓存/配置等环境能力（可选）。

- 监督与容错
  - 需求：参考监督策略（Supervisor Strategy），对 onError 的处理、重启/停止策略（**待澄清**）。
  - Actor 层级关系：父子 Actor 的失败传播语义（**待澄清**）。

- 可观测性
  - 需求：指标、日志、追踪（接口与采集点定义，具体后端如 Prometheus/OpenTelemetry **待澄清**）。


## 5. 非功能需求
- 性能：需要给出目标基准（消息吞吐、延迟、邮箱长度上限）— **待澄清**。
- 可靠性：消息投递语义（at-most-once/at-least-once/exactly-once）— **待澄清**。
- 兼容性：JDK 版本（当前 pom 为 Java 11，是否需要提升？）— **待澄清**。


## 6. 模块划分（建议草案）
- k-actor-core
  - Actor/ActorRef/ActorId/ActorContext
  - Mailbox/Dispatcher/Scheduler
  - Message API（ActorMessage、DeliveryOptions）
  - Supervision/Errors




说明：以上为建议命名与拆分，实际以最终选型为准。


## 7. MVP 范围（建议）
- 单进程内 Actor 基本运行与消息投递；
- ActorId 接口与默认 UUID/String 实现；
- 基于 Actor 类型的线程池分配与邮箱顺序保证；
- headers 使用 Map<String, String> 并以 JSON 序列化；DeliveryOptions 占位但不强制实现具体语义；
- ActorContext 抽象/基类，并在 Actor 实例化时传入；
- onTimer 基于 actor#tellSelf 的延迟调度。


## 8. 开放问题与待澄清项
1) DeliveryOptions 的字段与语义：是否包含超时、优先级、重试、截止时间等？如何与邮箱/调度交互？
2) 消息投递语义目标：at-most-once 还是至少一次？是否需要可配置重试与幂等支持？
3) 邮箱策略：是否默认有界？溢出策略（丢弃最新/最旧、阻塞、背压信号）？
4) 并发模型细节：每种 Actor 类型线程池大小配置方式、是否需要隔离/限流、是否需要时间片/公平调度？
5) 监督策略：onError 的分类与处理（重启/恢复/停止/升级）规则？父子层级与失败传播是否需要在 MVP 实现？
6) 地址/命名：ActorId 由谁分配？是否支持逻辑地址与动态发现？
7) 可观测性：是否纳入首版的指标/追踪？审计要求？
8) 兼容性：最低 JDK 版本与目标平台；是否需要 Android/Native 兼容考量？


## 9. 术语
- Actor：封装状态与行为的并发单元，通过消息异步交互。
- ActorRef：Actor 的引用，提供发送消息的接口。
- Mailbox：Actor 的消息队列。
- Dispatcher/Scheduler：将消息从邮箱分派给 Actor 执行的组件。
- Message：消息载体，包含 headers 与 body；不提供 Codec 扩展。
- Supervision：监督与容错策略。


## 10. 里程碑（建议草案）
- M1：核心 API 原型（Actor、ActorRef、ActorId、ActorMessage、本地调度/邮箱、基于类型的线程池、ActorContext 基类）
- M3：监督策略与可观测性基础
- M4：性能基线与优化


— 以上文档为草案，等待您的指示以补充“待澄清项”，随后可据此生成设计文档与最小实现计划。 —
