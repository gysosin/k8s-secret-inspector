# Repository Guidelines

## Project Structure & Module Organization
Source lives in `src/main/java`, with `SecretPoC.java` orchestrating kubeconfig vs in-cluster modes. Add support classes under the same package and mirror that structure inside `src/test/java` once tests exist. Kubernetes manifests (`secret.yaml`, `sa-role.yaml`, `deployment.yaml`) remain in the repository root for quick `kubectl apply -f deployment.yaml` style workflows, and Maven metadata stays centralized in `pom.xml`.

## Build, Test, and Development Commands
- `mvn clean package` builds against Java 11 and drops `target/kube-secret-poc-0.1.0-SNAPSHOT.jar`.
- `java -jar target/kube-secret-poc-0.1.0-SNAPSHOT.jar kubeconfig` runs locally using the active kubeconfig; set `SECRET_NAME`/`SECRET_NAMESPACE` first.
- `java -jar target/kube-secret-poc-0.1.0-SNAPSHOT.jar incluster` mimics the service-account path for pod-level debugging (works in KinD/Minikube).
- `kubectl apply -f secret.yaml -f sa-role.yaml -f deployment.yaml` provisions the demo stack for end-to-end checks.

## Coding Style & Naming Conventions
Use 4-space indentation, braces on the same line, and camelCase for methods/fields; constants stay in `UPPER_SNAKE_CASE`. Keep class names descriptive (`SecretReaderService`) and align Java packages with directory paths. YAML resources are lowercase with hyphenated filenames (`secret-reader-role.yaml`). Until a formatter plugin is added, rely on IDE Google Java Format or `spotless` if introduced later.

## Testing Guidelines
Place unit tests under `src/test/java` using the same package names as production code. Adopt JUnit 5 with Mockito to stub `CoreV1Api` interactions, and name files `{ClassName}Test`. Run `mvn test` before every PR; target coverage on kubeconfig discovery, error handling, and secret decoding logic.

## Commit & Pull Request Guidelines
There is no existing Git history, so follow Conventional Commits (`feat: add retry when secret missing`) to keep future logs searchable. Keep each commit scoped (docs vs code vs manifests) and rebase if multiple developers modify `SecretPoC.java`. PRs should include a concise summary, verification notes (e.g., `mvn clean package`, `kubectl apply --dry-run=client`), and links to the tracked issue.

## Security & Configuration Tips
Never check real secrets into `secret.yaml`; override values via `kubectl create secret ...` for production runs. Keep RBAC minimal by editing `sa-role.yaml` to the namespaces you actually target and rotate the ServiceAccount token if leaked.

<!-- global-tooling:v1 -->
## Global tooling (from ~/.claude/CLAUDE.md — that file wins on any conflict)
- Claude main session orchestrates only: plan, spec, review/verify (re-read diff, re-run tests), UI design, talk to Abhishek.
- Hands-on work goes to Codex: `~/.claude/bin/codex-job NAME MODEL EFFORT DIR PROMPT_FILE` (Bash run_in_background),
  then immediately `Monitor(command: "~/.claude/bin/codex-monitor NAME", timeout_ms: 1800000)` and re-arm until it ends;
  react to failures/STALL at once. Models: gpt-6.1-sol medium (coding), gpt-6.1-sol high / gpt-6-astra high (hard
  debugging, security), gpt-6-luna medium (look-ups). Prompt file = full spec ending with "short report".
- Claude subagents only for Claude-only tools or design taste; always pass an explicit model; TaskStop them as soon as
  their result is verified.
- Task board: `~/.claude/taskboard/tb start|update|done ... --project <repo name>` for every task; no secrets in notes.
- Safety: never print secrets; never kill parent PIDs / `kill -1` / `pkill -u` / `loginctl terminate*`; heavy compute
  on the dev VM; no AI attribution in commits or PRs; never use the Workflow tool.
- UIs: full width and height, panels scroll inside (no long pages), work on mobile; money-dash/task-board stack.
<!-- /global-tooling -->
