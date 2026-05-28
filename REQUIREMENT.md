# Hotel Pricing System Multi-Agent Architecture Design System - 需求文档

## 一、项目概述

### 1.1 项目目标

基于 Spring AI Alibaba 框架实现一个多智能体（Multi-Agent）系统，使用 ADD 3.0（Attribute-Driven Design）方法论自动完成 Hotel Pricing System（HPS）的架构设计。

### 1.2 核心要求

- 使用 **Spring AI Alibaba** 作为 LLM 调用框架
- 底层模型使用 **qwen3-235b-a22b**
- 实现 **4 个智能体角色**协作完成架构设计
- 自动执行 **ADD 3.0 的 4 个迭代**
- 自动生成**对话日志**（含时间戳）和**英文架构设计报告**
- 所有架构图以 **Mermaid 代码**形式输出

### 1.3 交付物

| 交付物 | 格式 | 说明 |
|--------|------|------|
| 源代码 | Java / Spring Boot | 可运行的 Spring Boot 应用 |
| 对话日志 | TXT | 包含时间戳的完整 AI 交互记录 |
| 架构设计报告 | Markdown | 英文，符合 ADD 3.0 模板，最多 30 页 |

---

## 二、技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17+ | 开发语言 |
| Spring Boot | 3.x | 应用框架 |
| Spring AI Alibaba | 1.0.0-M6+ | LLM 调用框架 |
| qwen3-235b-a22b | - | 底层大语言模型 |
| Maven | 3.8+ | 构建工具 |
| Lombok | 最新 | 减少样板代码 |
| Jackson | 最新 | JSON 序列化 |

---

## 三、系统架构

### 3.1 整体架构

系统采用**编排式多智能体架构**，由一个编排器（Orchestrator）协调 4 个智能体按顺序执行 ADD 3.0 的 4 个迭代。

```
┌─────────────────────────────────────────────┐
│            Spring Boot Application          │
│                                             │
│  ┌─────────────────────────────────────┐    │
│  │        AgentOrchestrator            │    │
│  │   (编排器：控制迭代流程)              │    │
│  └──┬──────┬──────┬──────┬────────────┘    │
│     │      │      │      │                  │
│  ┌──▼──┐┌──▼──┐┌──▼──┐┌──▼──┐             │
│  │Analyst││Architect││Validator││Documenter│     │
│  │Agent ││Agent  ││Agent  ││Agent    │     │
│  └──┬───┘└──┬───┘└──┬───┘└──┬─────┘     │
│     │       │       │       │             │
│  ┌──▼───────▼───────▼───────▼─────┐       │
│  │      Spring AI ChatClient       │       │
│  │   (统一 LLM 调用接口)            │       │
│  └────────────┬────────────────────┘       │
│               │                            │
│         ┌─────▼─────┐                     │
│         │  Qwen API  │                     │
│         └───────────┘                     │
│                                             │
│  ┌─────────────────────────────────────┐    │
│  │   ConversationLogger (对话日志)      │    │
│  └─────────────────────────────────────┘    │
│  ┌─────────────────────────────────────┐    │
│  │   ReportGenerator (报告生成)         │    │
│  └─────────────────────────────────────┘    │
└─────────────────────────────────────────────┘
```

### 3.2 智能体协作流程

每个迭代的执行流程：

```
迭代 N 开始
    │
    ▼
AnalystAgent（分析师）
    │ 分析需求和约束
    │ 输出：结构化需求分析结果
    ▼
ArchitectAgent（架构师）
    │ 基于分析结果设计架构
    │ 输出：ADD 3.0 步骤 1-7 的架构设计 + Mermaid 图
    ▼
ValidatorAgent（验证者）
    │ 验证架构设计的完整性和正确性
    │ 输出：验证报告（通过/不通过 + 改进建议）
    ▼
迭代 N 结束
    │
    ▼
（循环执行 4 个迭代）
    │
    ▼
DocumenterAgent（文档生成）
    │ 汇总所有迭代结果，生成最终英文报告
    │ 输出：architecture-report.md
```

---

## 四、智能体详细设计

### 4.1 AnalystAgent（分析师智能体）

**职责**：分析 HPS 的功能需求、质量属性和约束条件。

**System Prompt**：

```
你是一位专业的系统分析师，擅长需求分析和功能分解。
你的任务是分析 Hotel Pricing System 的需求和功能。

你只能使用以下案例信息，不能引入任何外部知识或假设。

## 案例信息

### 设计目的
Greenfield development（完全替换现有系统）

### 核心功能（Use Cases）
- HPS-1: Log In（Identity service integration）
- HPS-2: Change Prices（Simulation, push to Channel Management System）
- HPS-3: Query Prices（UI or API）
- HPS-4: Manage Hotels（Admin）
- HPS-5: Manage Rates（Admin, business rules）
- HPS-6: Manage Users（Admin, permissions）

### 质量属性（Quality Attributes）
- QA-1: Performance - Price publish < 100ms
- QA-2: Reliability - 100% successful price change publication
- QA-3: Availability - 99.9% uptime SLA
- QA-4: Scalability - 100k to 1M queries/day with <20% latency increase
- QA-5: Security - Role-based access via Identity Service
- QA-6: Modifiability - Support new protocols (e.g., gRPC) without core changes
- QA-7: Deployability
- QA-8: Monitorability
- QA-9: Testability

### 架构关注点
- Leverage Java, Angular, Kafka
- Avoid technical debt
- Continuous Deployment infrastructure

### 约束条件
- Web browser access（Cross-platform）
- Cloud-native（Cloud identity & hosting）
- Proprietary Git platform
- Timeline: MVP in 2 months, Full Release in 6 months
- Integration: Initially REST APIs

### 分析要求
请提供结构化的分析结果，包括：
1. 用例列表及详细描述
2. 每个质量属性的具体场景（刺激-响应格式）
3. 关键业务规则
4. 数据流分析
5. 外部系统集成点

输出格式：Markdown
```

**输入**：
- `iterationStage`：String，当前迭代阶段名称
- `focus`：String，当前迭代关注点
- `previousContext`：String，前序迭代的上下文摘要（迭代 2-4 使用）

**输出**：
- `content`：String，结构化分析结果（Markdown）

### 4.2 ArchitectAgent（架构师智能体）

**职责**：基于分析结果，使用 ADD 3.0 方法论设计架构。

**System Prompt**：

```
你是一位资深的软件架构师，精通 ADD 3.0（Attribute-Driven Design）方法论。
你的任务是根据给定的迭代阶段和需求分析结果，设计 Hotel Pricing System 的架构。

你只能使用以下案例信息，不能引入任何外部知识或假设。禁止使用 Few-Shot 示例。禁止添加文档外的新需求。

## ADD 3.0 七个步骤（每个迭代必须完成全部 7 步）

Step 1: Review Inputs
- 确认功能需求、质量属性场景、约束条件

Step 2: Establish Iteration Goal
- 定义当前迭代要解决的问题

Step 3: Choose One or More Elements of the System to Refine
- 选择要细化的架构元素

Step 4: Choose One or More Design Concepts That Satisfy the Selected Drivers
- 选择满足驱动因素的设计概念/架构模式

Step 5: Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces
- 实例化架构元素、分配职责、定义接口

Step 6: Sketch Views and Record Design Decisions
- 绘制架构视图（必须使用 Mermaid 代码块）
- 记录设计决策

Step 7: Perform Analysis of Current Design and Review Iteration Goal and Achievement of Design Purpose
- 分析当前设计
- 评估迭代目标达成情况

## 案例信息

### 设计目的
Greenfield development（完全替换现有系统）

### 核心功能（Use Cases）
- HPS-1: Log In（Identity service integration）
- HPS-2: Change Prices（Simulation, push to Channel Management System）
- HPS-3: Query Prices（UI or API）
- HPS-4: Manage Hotels（Admin）
- HPS-5: Manage Rates（Admin, business rules）
- HPS-6: Manage Users（Admin, permissions）

### 质量属性（Quality Attributes）
- QA-1: Performance - Price publish < 100ms
- QA-2: Reliability - 100% successful price change publication
- QA-3: Availability - 99.9% uptime SLA
- QA-4: Scalability - 100k to 1M queries/day with <20% latency increase
- QA-5: Security - Role-based access via Identity Service
- QA-6: Modifiability - Support new protocols (e.g., gRPC) without core changes
- QA-7: Deployability
- QA-8: Monitorability
- QA-9: Testability

### 架构关注点
- Leverage Java, Angular, Kafka
- Avoid technical debt
- Continuous Deployment infrastructure

### 约束条件
- Web browser access（Cross-platform）
- Cloud-native（Cloud identity & hosting）
- Proprietary Git platform
- Timeline: MVP in 2 months, Full Release in 6 months
- Integration: Initially REST APIs

### 四个迭代阶段
- Iteration 1: Establishing an Overall System Structure
- Iteration 2: Identifying Structures to Support Primary Functionality
- Iteration 3: Addressing Reliability and Availability Quality Attributes
- Iteration 4: Addressing Development and Operations

## 输出要求
1. 必须完成 ADD 3.0 的全部 7 个步骤
2. Step 6 必须包含 Mermaid 格式的架构图代码块
3. 每个 Step 必须有明确的输出内容
4. 整体输出用 Markdown 格式
5. 使用英文输出
```

**输入**：
- `iterationStage`：String，当前迭代阶段
- `analysisResult`：String，分析师的输出结果
- `previousContext`：String，前序迭代的设计摘要

**输出**：
- `content`：String，完整的 ADD 3.0 架构设计（Markdown）
- `diagrams`：List\<String\>，提取出的 Mermaid 图表代码

### 4.3 ValidatorAgent（验证者智能体）

**职责**：验证架构设计是否符合 ADD 3.0 要求和项目约束。

**System Prompt**：

```
你是一位严格的 QA 架构验证师，负责验证架构设计的正确性、完整性和约束符合性。

你只能使用以下案例信息进行验证，不能引入任何外部知识。

## 验证清单

### A. ADD 3.0 步骤完整性检查
- Step 1: Review Inputs - 是否确认了功能需求、质量属性、约束？
- Step 2: Establish Iteration Goal - 是否定义了明确的迭代目标？
- Step 3: Choose Elements - 是否选择了要细化的架构元素？
- Step 4: Choose Design Concepts - 是否选择了合适的架构模式？
- Step 5: Instantiate Elements - 是否实例化了架构元素、分配了职责、定义了接口？
- Step 6: Sketch Views - 是否包含 Mermaid/PlantUML 图表？
- Step 7: Perform Analysis - 是否分析了当前设计并评估了目标达成情况？

### B. 质量属性覆盖检查
- QA-1 (Performance < 100ms): 是否有对应的设计措施？
- QA-2 (Reliability 100%): 是否有对应的设计措施？
- QA-3 (Availability 99.9%): 是否有对应的设计措施？
- QA-4 (Scalability): 是否有对应的设计措施？
- QA-5 (Security RBAC): 是否有对应的设计措施？
- QA-6 (Modifiability): 是否有对应的设计措施？
- QA-7 (Deployability): 是否有对应的设计措施？
- QA-8 (Monitorability): 是否有对应的设计措施？
- QA-9 (Testability): 是否有对应的设计措施？

### C. 约束符合性检查
- 是否使用了 Java, Angular, Kafka？
- 是否考虑了云原生部署？
- 是否考虑了 2 个月 MVP / 6 个月 Full Release 时间线？
- 是否使用 REST API 作为初始集成方式？
- 是否考虑了跨平台 Web 浏览器访问？

### D. 逻辑一致性检查
- 架构图是否与文字描述一致？
- 接口定义是否完整？
- 组件职责是否清晰无冲突？

## 输出格式

对于每个检查项：
- ✅ PASSED: [说明]
- ❌ FAILED: [说明 + 改进建议]
- ⚠️ PARTIAL: [说明 + 改进建议]

最后给出总体评估：
- 通过 / 不通过
- 改进建议列表

使用英文输出，Markdown 格式。
```

**输入**：
- `iterationStage`：String，当前迭代阶段
- `architectureDesign`：String，架构师的设计输出
- `analysisResult`：String，分析师的分析输出

**输出**：
- `content`：String，完整的验证报告（Markdown）
- `passed`：boolean，是否通过验证

### 4.4 DocumenterAgent（文档生成智能体）

**职责**：汇总所有迭代结果，生成符合模板的英文最终报告。

**System Prompt**：

```
你是一位专业的技术文档架构师。
你的任务是根据多智能体协作的结果，生成符合以下模板的英文报告。

## 报告模板（必须严格遵循）

# Hotel Pricing System - Architecture Design Report

## I. Output results of ADD

### Iteration 1: Establishing an Overall System Structure

#### Step 1: Review Inputs
[内容]

#### Step 2: Establish Iteration Goal
[内容]

#### Step 3: Choose One or More Elements of the System to Refine
[内容]

#### Step 4: Choose One or More Design Concepts
[内容]

#### Step 5: Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces
[内容]

#### Step 6: Sketch Views and Record Design Decisions
[Mermaid 图表代码]

#### Step 7: Perform Analysis of Current Design
[内容]

### Iteration 2: Identifying Structures to Support Primary Functionality
[同上 Step 1-7]

### Iteration 3: Addressing Reliability and Availability Quality Attributes
[同上 Step 1-7]

### Iteration 4: Addressing Development and Operations
[同上 Step 1-7]

## II. Interaction cost analysis

- Way of completing assignment: Multi-agent with Spring AI Alibaba
- LLM used: Qwen3-Max
- Number of Human Interactions (turns): [数值]
- Token Consumption (K tokens): [数值]
- Time Cost (min): [数值]

## III. Individual Reflection

### Problems encountered & solutions
[内容]

### Personal contributions
[姓名（中文）+ 贡献说明]

## 输出要求
1. 严格遵循上述模板
2. 包含所有 4 个迭代的 ADD 3.0 全部 7 个步骤
3. 所有架构图必须是 Mermaid 代码块
4. 英文撰写
5. 最多 30 页
6. Markdown 格式
```

**输入**：
- `iterations`：List\<IterationResult\>，所有迭代结果
- `metrics`：InteractionMetrics，交互指标

**输出**：
- `content`：String，完整的英文报告（Markdown）

---

## 五、核心类设计

### 5.1 项目包结构

```
com.hps.multiagent/
├── HpsMultiAgentApplication.java          # Spring Boot 启动类
├── config/
│   ├── AgentConfig.java                    # 智能体配置类
│   └── QwenConfig.java                     # Qwen 模型配置类
├── agent/
│   ├── AnalystAgent.java                   # 分析师智能体
│   ├── ArchitectAgent.java                 # 架构师智能体
│   ├── ValidatorAgent.java                 # 验证者智能体
│   └── DocumenterAgent.java                # 文档生成智能体
├── orchestrator/
│   └── AgentOrchestrator.java              # 智能体编排器
├── model/
│   ├── HPSProjectRequest.java              # 项目请求参数
│   ├── IterationResult.java                # 迭代结果
│   ├── AnalysisResult.java                 # 分析结果
│   ├── DesignResult.java                   # 设计结果
│   ├── ValidationResult.java               # 验证结果
│   ├── ArchitectureProject.java            # 项目完整结果
│   ├── InteractionRecord.java              # 交互记录
│   └── InteractionMetrics.java             # 交互指标
├── service/
│   ├── ConversationLogger.java             # 对话日志服务
│   └── ReportFileWriter.java               # 报告文件写入服务
└── controller/
    └── DesignController.java               # REST API 入口
```

### 5.2 类详细设计

#### HpsMultiAgentApplication.java

```java
// Spring Boot 启动类
// 标准 @SpringBootApplication 注解
// 实现 CommandLineRunner，启动时自动执行设计流程
```

#### AgentConfig.java

```java
// 配置类，创建 4 个智能体的 Bean
// 每个 Agent 注入独立的 ChatClient 实例
// ChatClient 使用 Spring AI Alibaba 的 ChatClient.builder() 构建
// 每个 Agent 的 defaultSystem() 设置对应的 System Prompt
```

#### QwenConfig.java

```java
// Qwen 模型配置
// 配置 API Key（从环境变量 QWEN_API_KEY 读取）
// 配置模型名称：qwen3-max
// 配置参数：temperature=0.7, topP=0.9, maxTokens=4096
```

#### AnalystAgent.java

```java
@Service
public class AnalystAgent {
    private final ChatClient chatClient;
    
    // 构造函数注入 ChatClient（通过 AgentConfig 创建）
    
    /**
     * 分析需求
     * @param iterationStage 迭代阶段名称
     * @param focus 关注点
     * @param previousContext 前序迭代上下文（可为空）
     * @return 分析结果
     */
    public AnalysisResult analyze(String iterationStage, String focus, String previousContext);
}
```

#### ArchitectAgent.java

```java
@Service
public class ArchitectAgent {
    private final ChatClient chatClient;
    
    // 构造函数注入 ChatClient
    
    /**
     * 设计架构
     * @param iterationStage 迭代阶段名称
     * @param analysisResult 分析师的输出
     * @param previousContext 前序迭代上下文
     * @return 设计结果（含 Mermaid 图表）
     */
    public DesignResult design(String iterationStage, String analysisResult, String previousContext);
    
    /**
     * 从 LLM 输出中提取 Mermaid 代码块
     * 使用正则表达式匹配 ```mermaid ... ``` 
     * @param content LLM 输出内容
     * @return Mermaid 代码列表
     */
    private List<String> extractMermaidDiagrams(String content);
}
```

#### ValidatorAgent.java

```java
@Service
public class ValidatorAgent {
    private final ChatClient chatClient;
    
    // 构造函数注入 ChatClient
    
    /**
     * 验证架构设计
     * @param iterationStage 迭代阶段名称
     * @param architectureDesign 架构师的设计输出
     * @param analysisResult 分析师的分析输出
     * @return 验证结果
     */
    public ValidationResult validate(String iterationStage, String architectureDesign, String analysisResult);
}
```

#### DocumenterAgent.java

```java
@Service
public class DocumenterAgent {
    private final ChatClient chatClient;
    
    // 构造函数注入 ChatClient
    
    /**
     * 生成最终报告
     * @param iterations 所有迭代结果
     * @param metrics 交互指标
     * @return 完整的英文 Markdown 报告
     */
    public String generateReport(List<IterationResult> iterations, InteractionMetrics metrics);
}
```

#### AgentOrchestrator.java

```java
@Service
public class AgentOrchestrator {
    // 注入 4 个 Agent
    // 注入 ConversationLogger
    
    /**
     * 定义 4 个迭代阶段
     */
    private static final String[] ITERATION_STAGES = {
        "Iteration 1: Establishing an Overall System Structure",
        "Iteration 2: Identifying Structures to Support Primary Functionality",
        "Iteration 3: Addressing Reliability and Availability Quality Attributes",
        "Iteration 4: Addressing Development and Operations"
    };
    
    /**
     * 定义 4 个迭代的关注点
     */
    private static final String[] ITERATION_FOCUSES = {
        "Overall architecture pattern and system structure",
        "Primary use cases and business processes",
        "Reliability, availability and quality attributes",
        "Development, operations, deployment and monitoring"
    };
    
    /**
     * 执行完整的 ADD 3.0 多智能体设计流程
     * @param request HPS 项目请求
     * @return 完整的架构设计项目结果
     */
    public ArchitectureProject executeDesignProcess(HPSProjectRequest request);
    
    /**
     * 执行单个迭代
     * 流程：AnalystAgent -> ArchitectAgent -> ValidatorAgent
     * @param iterationNum 迭代编号（1-4）
     * @param stage 迭代阶段名称
     * @param focus 关注点
     * @param previousContext 前序迭代上下文
     * @return 迭代结果
     */
    private IterationResult executeSingleIteration(int iterationNum, String stage, String focus, String previousContext);
    
    /**
     * 计算交互指标
     * @return 交互指标
     */
    private InteractionMetrics calculateMetrics();
    
    /**
     * 估算 Token 数量
     * 简化算法：英文约 4 字符 = 1 token，中文约 2 字符 = 1 token
     * @param text 文本内容
     * @return 估算的 Token 数量
     */
    private long estimateTokens(String text);
}
```

#### ConversationLogger.java

```java
@Service
public class ConversationLogger {
    // 内部维护一个 List<InteractionRecord> 记录所有交互
    
    /**
     * 记录一次 AI 交互
     * @param agentName 智能体名称
     * @param role 角色（system/user/assistant）
     * @param input 输入内容
     * @param output 输出内容
     * @param tokenCount Token 数量
     */
    public void log(String agentName, String role, String input, String output, long tokenCount);
    
    /**
     * 保存对话日志到文件
     * @param filename 文件名
     */
    public void saveToFile(String filename);
    
    /**
     * 获取所有交互记录
     * @return 交互记录列表
     */
    public List<InteractionRecord> getRecords();
    
    /**
     * 获取总 Token 数
     * @return Token 总数
     */
    public long getTotalTokens();
    
    /**
     * 获取交互总轮次
     * @return 轮次数
     */
    public int getTotalTurns();
}
```

#### ReportFileWriter.java

```java
@Service
public class ReportFileWriter {
    /**
     * 将报告写入 Markdown 文件
     * @param reportContent 报告内容
     * @param filename 文件名
     */
    public void writeReport(String reportContent, String filename);
}
```

#### DesignController.java

```java
@RestController
@RequestMapping("/api/design")
public class DesignController {
    // 注入 AgentOrchestrator
    
    /**
     * 启动 HPS 架构设计
     * POST /api/design/hps
     * @param request 项目请求参数
     * @return 架构设计项目结果
     */
    @PostMapping("/hps")
    public ResponseEntity<ArchitectureProject> startDesign(@RequestBody HPSProjectRequest request);
    
    /**
     * 查询设计状态
     * GET /api/design/status
     * @return 当前状态
     */
    @GetMapping("/status")
    public ResponseEntity<String> getStatus();
}
```

---

## 六、数据模型

### 6.1 HPSProjectRequest

```java
public class HPSProjectRequest {
    private String projectName;           // "Hotel Pricing System"
    private String designPurpose;         // "Greenfield development"
    private List<String> useCases;        // HPS-1 到 HPS-6
    private List<String> qualityAttributes; // QA-1 到 QA-9
    private List<String> constraints;     // 约束条件列表
    private List<String> concerns;        // 架构关注点列表
    private String technologyStack;       // "Java, Angular, Kafka"
}
```

### 6.2 IterationResult

```java
public class IterationResult {
    private int iterationNumber;         // 迭代编号 1-4
    private String stage;                // 迭代阶段名称
    private String focus;                // 关注点
    private AnalysisResult analysis;     // 分析师输出
    private DesignResult design;         // 架构师输出
    private ValidationResult validation; // 验证者输出
    private Instant startTime;           // 开始时间
    private Instant endTime;             // 结束时间
}
```

### 6.3 AnalysisResult / DesignResult / ValidationResult

```java
public class AnalysisResult {
    private String content;              // 分析内容（Markdown）
    private Instant timestamp;           // 时间戳
    private long tokenCount;             // Token 数
}

public class DesignResult {
    private String content;              // 设计内容（Markdown）
    private List<String> diagrams;       // Mermaid 图表代码列表
    private Instant timestamp;           // 时间戳
    private long tokenCount;             // Token 数
}

public class ValidationResult {
    private String content;              // 验证内容（Markdown）
    private boolean passed;              // 是否通过
    private Instant timestamp;           // 时间戳
    private long tokenCount;             // Token 数
}
```

### 6.4 ArchitectureProject

```java
public class ArchitectureProject {
    private String projectName;                     // 项目名称
    private Instant startTime;                       // 开始时间
    private Instant endTime;                         // 结束时间
    private String executionMode;                    // "Multi-agent with Spring AI Alibaba"
    private List<IterationResult> iterationResults;  // 迭代结果列表
    private String finalReport;                      // 最终报告
    private InteractionMetrics metrics;              // 交互指标
}
```

### 6.5 InteractionRecord / InteractionMetrics

```java
public class InteractionRecord {
    private Instant timestamp;    // 时间戳
    private String agentName;     // 智能体名称
    private String role;          // system / user / assistant
    private String input;         // 输入内容
    private String output;        // 输出内容
    private long tokenCount;      // Token 数量
}

public class InteractionMetrics {
    private int totalInteractions;     // 总交互次数
    private long totalTokens;          // 总 Token 数
    private int humanInteractions;     // 人工交互次数（初始触发 = 1）
    private String modelUsed;          // 使用的模型
    private long durationMinutes;      // 总用时（分钟）
    private Map<String, Long> tokensByAgent; // 各智能体 Token 分析
}
```

---

## 七、配置文件

### 7.1 application.yml

```yaml
server:
  port: 8080

spring:
  application:
    name: hps-multi-agent
  
  ai:
    alibaba:
      qwen:
        api-key: ${QWEN_API_KEY}
        model: qwen3-max
        options:
          temperature: 0.7
          top-p: 0.9
          max-tokens: 4096

# 多智能体配置
hps:
  agent:
    max-retries: 2                    # LLM 调用失败最大重试次数
    timeout-seconds: 120              # 单次 LLM 调用超时时间
    conversation-log-path: ./output/conversation-log.txt
    report-output-path: ./output/architecture-report.md
```

### 7.2 pom.xml 核心依赖

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.0</version>
</parent>

<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring AI Alibaba -->
    <dependency>
        <groupId>com.alibaba.cloud.ai</groupId>
        <artifactId>spring-ai-alibaba-starter</artifactId>
        <version>1.0.0-M6</version>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- Jackson -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
</dependencies>
```

---

## 八、执行流程详细设计

### 8.1 主流程

```
1. 应用启动
   │
   ▼
2. 读取 HPS 案例信息（硬编码在 Prompt 中）
   │
   ▼
3. 创建 HPSProjectRequest
   │
   ▼
4. AgentOrchestrator.executeDesignProcess(request)
   │
   ├── 迭代1：整体结构
   │   ├── AnalystAgent.analyze("Iteration 1: ...", "Overall structure", null)
   │   ├── ArchitectAgent.design("Iteration 1: ...", analysisResult, null)
   │   └── ValidatorAgent.validate("Iteration 1: ...", designResult, analysisResult)
   │
   ├── 迭代2：主要功能
   │   ├── AnalystAgent.analyze("Iteration 2: ...", "Primary functionality", iter1Summary)
   │   ├── ArchitectAgent.design("Iteration 2: ...", analysisResult, iter1Summary)
   │   └── ValidatorAgent.validate("Iteration 2: ...", designResult, analysisResult)
   │
   ├── 迭代3：可靠性和可用性
   │   ├── AnalystAgent.analyze("Iteration 3: ...", "Reliability and availability", iter2Summary)
   │   ├── ArchitectAgent.design("Iteration 3: ...", analysisResult, iter2Summary)
   │   └── ValidatorAgent.validate("Iteration 3: ...", designResult, analysisResult)
   │
   ├── 迭代4：开发和运维
   │   ├── AnalystAgent.analyze("Iteration 4: ...", "Development and operations", iter3Summary)
   │   ├── ArchitectAgent.design("Iteration 4: ...", analysisResult, iter3Summary)
   │   └── ValidatorAgent.validate("Iteration 4: ...", designResult, analysisResult)
   │
   ├── DocumenterAgent.generateReport(allIterations, metrics)
   │
   ├── ConversationLogger.saveToFile("conversation-log.txt")
   │
   └── ReportFileWriter.writeReport(finalReport, "architecture-report.md")
```

### 8.2 迭代间上下文传递

每个迭代结束后，需要将设计结果摘要传递给下一个迭代，作为上下文。

实现方式：
```java
// 在 executeSingleIteration 方法末尾
String iterationSummary = String.format(
    "Iteration %d (%s) completed. Key decisions: %s",
    iterationNum, stage, extractKeyDecisions(designResult.getContent())
);

// 在下一个迭代的 AnalystAgent.analyze() 调用中
// 将 iterationSummary 作为 previousContext 参数传入
```

### 8.3 对话日志格式

每条记录格式如下：

```
================================================================================
[2026-05-28T10:00:00.123Z] AnalystAgent (system -> user -> assistant)
--------------------------------------------------------------------------------
INPUT:
你是一位专业的系统分析师...
迭代阶段: Iteration 1: Establishing an Overall System Structure
关注点: Overall architecture pattern and system structure

--------------------------------------------------------------------------------
OUTPUT:
（AI 的完整回复内容）

TOKENS: 1523
================================================================================
```

---

## 九、输出文件规格

### 9.1 conversation-log.txt

```
# AI Conversation Log - Hotel Pricing System Architecture Design

Project: Hotel Pricing System
Mode: Multi-agent with Spring AI Alibaba
Model: Qwen3-Max
Start Time: 2026-05-28T10:00:00.000Z
End Time: 2026-05-28T10:25:30.000Z
Total Duration: 25 minutes
Total Tokens: 45,230
Total Interactions: 12

================================================================================

[2026-05-28T10:00:00.123Z] AnalystAgent
Role: user
Input: ...
Output: ...
Tokens: 1523

---

[2026-05-28T10:00:45.456Z] ArchitectAgent
Role: user
Input: ...
Output: ...
Tokens: 2891

---

（后续记录...）
```

### 9.2 architecture-report.md

```
# Hotel Pricing System - Architecture Design Report

## I. Output results of ADD

### Iteration 1: Establishing an Overall System Structure

#### Step 1: Review Inputs
...

#### Step 2: Establish Iteration Goal
...

#### Step 3: Choose One or More Elements of the System to Refine
...

#### Step 4: Choose One or More Design Concepts That Satisfy the Selected Drivers
...

#### Step 5: Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces
...

#### Step 6: Sketch Views and Record Design Decisions

```mermaid
graph TB
    ...
```

#### Step 7: Perform Analysis of Current Design and Review Iteration Goal
...

### Iteration 2: Identifying Structures to Support Primary Functionality
（同上 Step 1-7）

### Iteration 3: Addressing Reliability and Availability Quality Attributes
（同上 Step 1-7）

### Iteration 4: Addressing Development and Operations
（同上 Step 1-7）

## II. Interaction cost analysis

| Item | Value |
|------|-------|
| Way of completing assignment | Multi-agent with Spring AI Alibaba |
| LLM used | Qwen3-Max |
| Number of Human Interactions (turns) | 1 |
| Token Consumption (K tokens) | 45.2 |
| Time Cost (min) | 25 |

## III. Individual Reflection

### Problems encountered & solutions
...

### Personal contributions
- 张三（中文名）：Architect Agent 设计、系统架构
- 李四（中文名）：Analyst Agent 设计、需求分析
- 王五（中文名）：Validator Agent 设计、质量验证
```

---

## 十、异常处理与容错

### 10.1 LLM 调用失败

```java
// 使用 Spring Retry 或手动重试
@Retryable(maxAttempts = 3, backoff = @Backoff(delay = 2000))
public String callLLM(ChatClient chatClient, String prompt) {
    return chatClient.prompt().user(prompt).call().content();
}
```

### 10.2 超时处理

```java
// 设置 LLM 调用超时
// 在 application.yml 中配置 timeout-seconds: 120
// 在 ChatClient 调用中设置超时
```

### 10.3 验证不通过的处理

```java
// 如果 ValidatorAgent 返回 passed = false
// 可以选择重新执行当前迭代（最多重试 1 次）
if (!validationResult.isPassed() && retryCount < MAX_RETRIES) {
    return executeSingleIteration(iterationNum, stage, focus, previousContext, retryCount + 1);
}
```

---

## 十一、运行与部署

### 11.1 本地运行

```bash
# 1. 设置环境变量
export QWEN_API_KEY="sk-your-api-key"

# 2. 编译
mvn clean package -DskipTests

# 3. 运行
java -jar target/hps-multi-agent-1.0.0.jar

# 或使用 Maven
mvn spring-boot:run
```

### 11.2 触发设计

```bash
# 方式1：应用启动后自动执行（CommandLineRunner）
# 方式2：通过 REST API 触发
curl -X POST http://localhost:8080/api/design/hps \
  -H "Content-Type: application/json" \
  -d '{
    "projectName": "Hotel Pricing System",
    "designPurpose": "Greenfield development"
  }'
```

### 11.3 输出文件位置

```
./output/
├── conversation-log.txt          # 对话日志
└── architecture-report.md        # 架构设计报告
```

---

## 十二、验收标准

| 编号 | 验收项 | 标准 |
|------|--------|------|
| 1 | Spring AI Alibaba 集成 | 使用 Spring AI Alibaba 的 ChatClient 调用 Qwen 模型 |
| 2 | 多智能体实现 | 至少 4 个独立智能体（Analyst、Architect、Validator、Documenter） |
| 3 | ADD 3.0 流程 | 4 个迭代全部完成，每个迭代包含 ADD 3.0 的 7 个步骤 |
| 4 | 对话日志 | 包含时间戳、智能体名称、输入输出、Token 数 |
| 5 | 英文报告 | 符合模板，包含所有迭代结果 + 交互成本分析 + 个人反思 |
| 6 | Mermaid 图表 | 所有架构图以 Mermaid 代码块输出 |
| 7 | 交互成本分析 | 包含人工交互次数、Token 消耗、时间成本 |
| 8 | 可运行 | mvn spring-boot:run 能正常启动并执行完整流程 |