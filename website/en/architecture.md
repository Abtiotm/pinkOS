# Architecture

![PinkOS layered architecture](/images/architecture.svg)

CLI, REST, and scheduled triggers converge on `AgentService`. The synchronous, self-owned `ReActLoop` coordinates an explicit provider map, unified memory, and sandboxed tools. Sessions and the `tool_invocations` and `llm_calls` audit stages are persisted in SQLite.

## Invariants

- JDK 21 with no downgrade
- Synchronous execution without reactive or asynchronous frameworks
- Self-implemented ReAct; Spring AI automatic tool execution disabled
- Providers selected through explicit name mapping
- File, shell, and HTTP actions checked by allowlists
- Secrets supplied only through environment variables
