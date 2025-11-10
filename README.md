# Kubernetes Secret PoC

A Spring Boot service that exposes a secure HTTP API (plus Swagger + lightweight UI) for inspecting Kubernetes Secrets. It can authenticate with the cluster either via your kubeconfig or in-cluster service-account credentials, making it handy for local diagnostics and in-cluster demos.

## Features

- **Dual runtime modes**: kubeconfig or in-cluster credentials selected via property/env.
- **Secret explorer UI**: browser-based helper that stores Basic Auth credentials, builds `/api/secrets` queries, and formats responses.
- **Swagger UI**: live documentation and test harness exposed under `/swagger`.
- **RBAC-friendly**: service account, role, and binding manifests included.
- **Docker/Kubernetes ready**: containerized build plus deployment YAML (with optional NodePort service) to launch in any cluster.

## Prerequisites

- Java 11+ and Maven 3.8+ (for building/running the jar).
- Docker (for container-based workflows).
- Access to a Kubernetes cluster (Docker Desktop, Kind, Minikube, etc.) with permissions to create secrets/roles/deployments.

## Build the application

```powershell
mvn clean package
```

The runnable artifact is placed at `target/kube-secret-poc-0.1.0-SNAPSHOT.jar`.

## Configuration reference

| Property | Environment | Default | Description |
| --- | --- | --- | --- |
| `kubernetes.mode` | `KUBERNETES_MODE` | `kubeconfig` | Switch to `incluster` so the pod-mounted token is used. |
| `kubernetes.kubeconfig-path` | `KUBERNETES_KUBECONFIG_PATH` | `KUBECONFIG` env or `~/.kube/config` | Override kubeconfig location for local runs. |
| `api.security.username` | `API_SECURITY_USERNAME` | `admin` | Username for HTTP Basic authentication. |
| `api.security.password` | `API_SECURITY_PASSWORD` | `changeme` | Password for HTTP Basic authentication. |

Any of these can be provided via `--kubernetes.*` arguments, environment variables, or `application.properties` overrides.

## Running locally

### 1. Plain JVM

```powershell
set API_SECURITY_USERNAME=demo
set API_SECURITY_PASSWORD=demo123
java -jar target/kube-secret-poc-0.1.0-SNAPSHOT.jar --kubernetes.mode=kubeconfig
```

Visit:

- UI: `http://localhost:8080/`
- Swagger UI: `http://localhost:8080/swagger`
- REST example: `curl -u demo:demo123 "http://localhost:8080/api/secrets?namespace=default&name=my-secret"`

### 2. Docker container (local kubeconfig)

```powershell
docker build -t kube-secret-poc:latest .
docker run --rm -p 8080:8080 ^
  -e KUBERNETES_MODE=kubeconfig ^
  -e API_SECURITY_USERNAME=demo ^
  -e API_SECURITY_PASSWORD=demo123 ^
  -v %USERPROFILE%\.kube\config:/root/.kube/config:ro ^
  kube-secret-poc:latest
```

The container inherits your kubeconfig and serves the UI/API on port `8080`.

## Kubernetes deployment

1. **Build & push** an image accessible by your cluster (example tag: `<registry>/kube-secret-poc:latest`). Update `deployment.yaml` to reference it.
2. **Provision RBAC**: `kubectl apply -f sa-role.yaml` (creates ServiceAccount + Role + RoleBinding, scoped to namespace `default` by default).
3. **Deploy the app**: set `API_SECURITY_USERNAME`/`API_SECURITY_PASSWORD` (either inline in `deployment.yaml` or via a Secret) and apply the manifest:  
   `kubectl apply -f deployment.yaml`
4. *(Optional)* expose it with the provided NodePort service for local testing:  
   `kubectl apply -f service-nodeport.yaml` → access via `http://<node-ip>:30087/`.
5. **Seed demo data**: `kubectl apply -f secret.yaml` to create a sample `demo` Secret.
6. **Verify**:  
   ```powershell
   curl -u demo:demo123 "http://localhost:30087/api/secrets?namespace=default&name=demo"
   ```

Port-forwarding alternative (no NodePort required):

```powershell
kubectl port-forward deploy/secret-poc 8080:8080
start http://localhost:8080/swagger
```

## Test assets

- `secret.yaml` – Creates a demo Secret (`demo`) in `default` for smoke testing.
- `sa-role.yaml` – ServiceAccount (`secret-reader`) plus Role/RoleBinding with `get/list` on Secrets.
- `deployment.yaml` – Runs the Spring Boot container using in-cluster auth.
- `service-nodeport.yaml` – Optional NodePort (30087) for host access during demos.

Apply everything for a full end-to-end environment:

```powershell
kubectl apply -f secret.yaml -f sa-role.yaml -f deployment.yaml -f service-nodeport.yaml
```

## API quick reference

| HTTP Method | Path | Notes |
| --- | --- | --- |
| `GET` | `/api/secrets?namespace=<ns>&name=<secret>` | Returns a single Secret. |
| `GET` | `/api/secrets?namespace=<ns>` | Lists Secrets within a namespace. |
| `GET` | `/api/secrets?allNamespaces=true` | Lists Secrets cluster-wide (requires cluster-level RBAC). |

- All endpoints require HTTP Basic auth (`Authorization: Basic ...`).
- `SecretDto` response includes `name`, `namespace`, `labels`, and decoded `data` map.

## Troubleshooting

- **401 Unauthorized**: Confirm credentials via env/props or use the UI to set them before querying.
- **403 Forbidden**: Service account or kubeconfig user lacks `get/list` on secrets; run `kubectl auth can-i get secrets ...` to confirm.
- **404 Not Found**: Secret or namespace does not exist; verify with `kubectl get secret <name> -n <ns>`.
- **TLS / connection issues**: ensure kubeconfig has valid certificates and the API server is reachable.
- **Binary text in responses**: data is already decoded to UTF-8; no additional Base64 decoding is necessary.

## Cleaning up

```powershell
kubectl delete -f service-nodeport.yaml -f deployment.yaml -f sa-role.yaml -f secret.yaml
```

This removes the app, RBAC resources, demo secret, and optional NodePort service.
