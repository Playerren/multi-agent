# HPS Multi-Agent Architecture Design System

基于 **Spring AI** + **Qwen3 (通义千问)** 的多智能体架构设计系统，实现 ADD 3.0（Attribute-Driven Design）方法论，为 Hotel Pricing System 自动生成架构设计文档。

## 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                    DesignController                      │
│                  POST /api/design/hps                    │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────┐
│                  AgentOrchestrator                        │
│            (4 轮迭代编排 + 上下文传递)                      │
│                                                          │
│  ┌──────────┐   ┌──────────┐   ┌──────────┐   ┌───────┐ │
│  │ Analyst  │──▶│Architect │──▶│Validator │──▶│Docum- │ │
│  │  Agent   │   │  Agent   │   │  Agent   │   │enter  │ │
│  └──────────┘   └──────────┘   └──────────┘   └───────┘ │
└──────────────────────────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────┐
│              Qwen3-235b-a22b (DashScope)                 │
│           via OpenAI Compatible API                       │
└──────────────────────────────────────────────────────────┘
```

## 智能体角色

| 智能体 | 职责 | 输出 |
|--------|------|------|
| **AnalystAgent** | 需求分析、功能分解、质量属性识别 | 分析报告 |
| **ArchitectAgent** | 架构设计、模式选择、Mermaid 图表生成 | 架构设计方案 + 图表 |
| **ValidatorAgent** | 架构评审、质量属性验证、ATAM 评估 | 验证报告（PASS/FAIL） |
| **DocumenterAgent** | 生成最终架构文档、汇总所有迭代成果 | 架构报告 (Markdown) |

## 迭代流程

系统执行 **4 轮迭代**，每轮关注不同阶段：

1. **Iteration 1 - 初始分析**：功能分解 + 初步架构 + 验证
2. **Iteration 2 - 深入设计**：质量属性驱动设计 + 深度架构 + ATAM 评估
3. **Iteration 3 - 架构完善**：架构优化 + 完善方案 + 最终验证
4. **Iteration 4 - 文档生成**：汇总所有迭代结果，生成最终报告

每轮迭代中，前一 Agent 的输出会作为上下文传递给下一个 Agent，验证不通过时反馈给架构师重新设计。

## 技术栈

- **Java 17** + **Spring Boot 3.3.0**
- **Spring AI 1.0.0-M6**（OpenAI 兼容模式）
- **Qwen3-235b-a22b**（通过 DashScope OpenAI 兼容接口）
- **Lombok**（代码简化）

## 快速开始

### 前置条件

- JDK 17+
- Maven 3.8+
- [大模型选型](https://www.qianwenai.com/models/qwen3-235b-a22b?accounttraceid=74cdd6c0d58b48f987ca4e2098912100cgqj&cspNonce=JfEE7W04Lr )
- DashScope API Key（[获取地址](https://dashscope.console.aliyun.com/)）

### 构建与运行

```bash
# 1. 设置 API Key
export QWEN_API_KEY=sk-your-dashscope-api-key

# 2. 编译打包
mvn clean package -DskipTests

# 3. 启动应用
java -jar target/hps-multi-agent-1.0.0-SNAPSHOT.jar
```

### 使用 API 触发设计流程

```bash
# 启动设计流程（使用默认 HPS 参数）
curl -X POST http://localhost:8080/api/design/hps \
  -H "Content-Type: application/json"

# 查询当前状态
curl http://localhost:8080/api/design/status

# 获取最终结果
curl http://localhost:8080/api/design/result
```

### 自定义参数

```bash
curl -X POST http://localhost:8080/api/design/hps \
  -H "Content-Type: application/json" \
  -d '{
    "projectName": "Hotel Pricing System",
    "designPurpose": "Greenfield development",
    "useCases": [
      "HPS-1: Log In",
      "HPS-2: Change Prices"
    ],
    "qualityAttributes": [
      "QA-1: Performance - Price publish < 100ms",
      "QA-2: Reliability - 100% successful price change"
    ],
    "constraints": [
      "Cloud-native",
      "REST APIs"
    ],
    "concerns": [
      "Leverage Java, Angular, Kafka"
    ],
    "technologyStack": "Java, Angular, Kafka"
  }'
```

## 输出文件

设计完成后，自动在 `./output/` 目录下生成：

| 文件 | 说明 |
|------|------|
| `conversation-log.txt` | 完整对话日志（含时间戳、Token 统计） |
| `architecture-report.md` | 英文架构设计报告（含 Mermaid 图表） |

## 项目结构

```
src/main/java/com/hps/multiagent/
├── HpsMultiAgentApplication.java    # 启动类
├── agent/
│   ├── AnalystAgent.java            # 分析师智能体
│   ├── ArchitectAgent.java          # 架构师智能体
│   ├── ValidatorAgent.java          # 验证者智能体
│   └── DocumenterAgent.java         # 文档生成智能体
├── config/
│   ├── QwenConfig.java              # Qwen 模型配置
│   └── AgentConfig.java             # 智能体 ChatClient + Prompt 配置
├── controller/
│   └── DesignController.java        # REST API 入口
├── model/
│   ├── HPSProjectRequest.java       # 项目请求参数
│   ├── AnalysisResult.java          # 分析结果
│   ├── DesignResult.java            # 设计结果
│   ├── ValidationResult.java        # 验证结果
│   ├── IterationResult.java         # 迭代结果
│   ├── ArchitectureProject.java     # 项目完整结果
│   ├── InteractionRecord.java       # 交互记录
│   └── InteractionMetrics.java      # 交互指标
├── orchestrator/
│   └── AgentOrchestrator.java       # 编排器（4 轮迭代）
└── service/
    ├── ConversationLogger.java      # 对话日志记录
    └── ReportFileWriter.java        # 报告文件写入
```

## 配置项

在 `application.yml` 中可调整的参数：

```yaml
spring:
  ai:
    openai:
      api-key: ${QWEN_API_KEY}                        # DashScope API Key
      base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
      chat:
        options:
          model: qwen3-235b-a22b                       # 模型名称
          temperature: 0.7                              # 生成温度
          top-p: 0.9                                    # Top-P 采样
          max-tokens: 4096                              # 单次最大 Token

hps:
  agent:
    max-retries: 2                                     # 验证失败最大重试次数
    timeout-seconds: 120                               # 单次调用超时
    conversation-log-path: ./output/conversation-log.txt
    report-output-path: ./output/architecture-report.md
```
