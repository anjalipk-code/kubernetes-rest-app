# Kubernetes REST App

A simple Spring Boot REST API application with Docker and Kubernetes deployment support.

## Table of Contents
- [Overview](#overview)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Local Development](#local-development)
- [Building the Application](#building-the-application)
- [Docker Setup](#docker-setup)
- [Kubernetes Deployment](#kubernetes-deployment)
- [Testing](#testing)
- [Kubernetes Dashboard](#kubernetes-dashboard)
- [End-to-End Workflow](#end-to-end-workflow)
- [Troubleshooting](#troubleshooting)

---

## Overview

This project is a Spring Boot REST API application that provides simple endpoints for testing. It includes:
- **REST Endpoints** for basic operations
- **Docker Support** for containerization
- **Kubernetes Manifests** for orchestration
- **Health Checks** using Spring Boot Actuator

### Technology Stack
- **Java 21**
- **Spring Boot 3.3.1**
- **Maven** for build management
- **Docker** for containerization
- **Kubernetes** for orchestration

---

## Prerequisites

### System Requirements
- **Java 21** or higher
- **Maven 3.6+** or **Gradle 7.0+**
- **Docker** 20.10+
- **Minikube** or any Kubernetes cluster
- **kubectl** 1.24+

### Installation

#### Install Java 21
```bash
# Ubuntu/Debian
sudo apt-get install openjdk-21-jdk

# Verify installation
java -version
```

#### Install Maven
```bash
# Ubuntu/Debian
sudo apt-get install maven

# Verify installation
mvn --version
```

#### Install Docker
```bash
# Ubuntu/Debian
sudo apt-get install docker.io

# Add user to docker group
sudo usermod -aG docker $USER

# Verify installation
docker --version
```

#### Install Minikube
```bash
# Download and install
curl -LO https://github.com/kubernetes/minikube/releases/download/latest/minikube-linux-amd64
sudo install minikube-linux-amd64 /usr/local/bin/minikube

# Verify installation
minikube version
```

#### Install kubectl
```bash
# Download kubectl
curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"

# Install
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl

# Verify installation
kubectl version --client
```

---

## Project Structure

```
TestSampleProjects/
├── src/
│   └── main/
│       └── java/
│           └── org/
│               └── example/
│                   ├── Main.java                 # Spring Boot Application
│                   └── HelloController.java      # REST Controller
├── pom.xml                                       # Maven Configuration
├── build.gradle                                  # Gradle Configuration
├── Dockerfile                                    # Docker Build Configuration
├── .dockerignore                                 # Docker Ignore File
├── k8s-namespace.yaml                           # Kubernetes Namespace
├── k8s-deployment.yaml                          # Kubernetes Deployment
├── k8s-service.yaml                             # Kubernetes Service
└── README.md                                     # This file
```

---

## Local Development

### Clone and Navigate
```bash
cd ~/IdeaProjects/kubernetes-rest-app
```

### Run with Maven
```bash
# Run the application
mvn spring-boot:run

# Application starts on http://localhost:8080
```

### Run with Gradle
```bash
# Run the application
./gradlew bootRun

# Application starts on http://localhost:8080
```

### Test Endpoints
```bash
# Root endpoint
curl http://localhost:8080/

# Loop endpoint with default count (5)
curl http://localhost:8080/loop

# Loop endpoint with custom count
curl http://localhost:8080/loop?count=10

# Health check endpoint
curl http://localhost:8080/actuator/health
```

---

## Building the Application

### Using Maven
```bash
# Clean and package
mvn clean package

# Output: target/kubernetes-rest-app-1.0-SNAPSHOT.jar
```

### Using Gradle
```bash
# Clean and build
./gradlew clean build

# Output: build/libs/kubernetes-rest-app-1.0-SNAPSHOT.jar
```

### Run JAR Directly
```bash
# Maven JAR
java -jar target/kubernetes-rest-app-1.0-SNAPSHOT.jar

# Gradle JAR
java -jar build/libs/kubernetes-rest-app-1.0-SNAPSHOT.jar
```

---

## Docker Setup

### Build Docker Image
```bash
cd ~/IdeaProjects/kubernetes-rest-app

# Build the image
sudo docker build -t spring-boot-rest-app:1.0 .

# Verify image created
docker images | grep spring-boot-rest-app
```

### Run Docker Container
```bash
# Run container
sudo docker run -p 8080:8080 spring-boot-rest-app:1.0

# Run in detached mode
sudo docker run -d -p 8080:8080 --name spring-boot-app spring-boot-rest-app:1.0

# View logs
docker logs -f spring-boot-app

# Stop container
docker stop spring-boot-app

# Remove container
docker rm spring-boot-app
```

### Test Docker Container
```bash
# While container is running
curl http://localhost:8080/
curl http://localhost:8080/loop?count=10
```

### Docker Commands Reference
```bash
# List images
docker images

# List running containers
docker ps

# List all containers
docker ps -a

# View container logs
docker logs <container-id>

# Execute command in container
docker exec -it <container-id> /bin/bash

# Remove image
docker rmi spring-boot-rest-app:1.0
```

---

## Kubernetes Deployment

### Prerequisites
```bash
# Start Minikube
minikube start

# Verify status
kubectl cluster-info

# Check nodes
kubectl get nodes
```

### Load Docker Image into Minikube
```bash
# Load the local Docker image into Minikube
minikube image load spring-boot-rest-app:1.0

# Verify image is loaded
minikube image ls | grep spring-boot-rest-app
```

### Deploy to Kubernetes

#### Step 1: Create Namespace
```bash
cd ~/IdeaProjects/kubernetes-rest-app

kubectl apply -f k8s-namespace.yaml

# Verify namespace created
kubectl get namespaces
```

#### Step 2: Deploy Application
```bash
# Deploy the application
kubectl apply -f k8s-deployment.yaml -n spring-boot-ns

# Verify deployment
kubectl get deployment -n spring-boot-ns
kubectl get pods -n spring-boot-ns
```

#### Step 3: Create Service
```bash
# Create the service
kubectl apply -f k8s-service.yaml -n spring-boot-ns

# Verify service created
kubectl get svc -n spring-boot-ns
```

### Kubernetes Manifest Files

#### k8s-namespace.yaml
- Creates a dedicated namespace `spring-boot-ns`

#### k8s-deployment.yaml
- **Replicas**: 3 pod replicas
- **Image**: `spring-boot-rest-app:1.0`
- **Port**: 8080
- **Resources**: 256Mi memory request, 512Mi limit
- **Health Checks**: Liveness and readiness probes

#### k8s-service.yaml
- **Type**: LoadBalancer
- **Port**: 80 (external) → 8080 (container)
- **Selector**: Targets spring-boot-app pods

---

## Testing

### Verify Deployment Status
```bash
# Check pods running
kubectl get pods -n spring-boot-ns

# Check deployment status
kubectl get deployment spring-boot-app -n spring-boot-ns

# Detailed pod information
kubectl describe pod <pod-name> -n spring-boot-ns
```

### Access Application

#### Using Port Forward
```bash
# Terminal 1: Port forward service to localhost
kubectl port-forward svc/spring-boot-app-service 8080:80 -n spring-boot-ns

# Terminal 2: Test endpoints
curl http://localhost:8080/
curl http://localhost:8080/loop?count=10
curl http://localhost:8080/actuator/health
```

### Test REST Endpoints

#### Endpoint 1: Root
```bash
curl http://localhost:8080/

# Response: Hello and welcome!
```

#### Endpoint 2: Loop
```bash
curl http://localhost:8080/loop

# Response:
# i = 1
# i = 2
# i = 3
# i = 4
# i = 5
```

#### Endpoint 3: Loop with Parameter
```bash
curl http://localhost:8080/loop?count=10

# Response:
# i = 1
# i = 2
# ... (up to 10)
```

#### Endpoint 4: Health Check
```bash
curl http://localhost:8080/actuator/health

# Response:
# {"status":"UP"}
```

### View Logs
```bash
# View all pod logs
kubectl logs -f deployment/spring-boot-app -n spring-boot-ns

# View specific pod logs
kubectl logs -f <pod-name> -n spring-boot-ns

# View last 100 lines
kubectl logs --tail=100 <pod-name> -n spring-boot-ns
```

### Scale Deployment
```bash
# Scale to 5 replicas
kubectl scale deployment spring-boot-app --replicas=5 -n spring-boot-ns

# Verify scaling
kubectl get pods -n spring-boot-ns
```

### Execute Commands in Pod
```bash
# Open shell in pod
kubectl exec -it <pod-name> -n spring-boot-ns -- /bin/bash

# Run command in pod
kubectl exec <pod-name> -n spring-boot-ns -- curl http://localhost:8080/
```

---

## Kubernetes Dashboard

### Access Dashboard
```bash
# Open Kubernetes dashboard in browser
minikube dashboard

# Or get dashboard URL manually
minikube dashboard --url
```

### Dashboard Features
The dashboard allows you to:

**View Resources:**
- Select `spring-boot-ns` namespace from dropdown
- View **Deployments**: See `spring-boot-app` deployment status
- View **Pods**: See all 3+ running pod replicas
- View **Services**: See `spring-boot-app-service` configuration
- View **Events**: See all Kubernetes events and errors

**Monitor Performance:**
- CPU and Memory usage graphs
- Pod restart counts
- Pod uptime and age
- Node assignments

**Manage Workloads:**
- Scale replicas up/down
- View pod logs directly in dashboard
- Access pod shell (exec)
- Delete pods/deployments

### What to Look For
✅ **Pod Status**: All pods should show `Running`
✅ **Ready**: Should show `1/1` (ready out of total)
✅ **Restarts**: Should be `0` (no crashes)
✅ **Age**: Shows pod uptime
✅ **Events**: Check for any warning/error events

---

## Advanced Testing with Curl

### Setup Port Forward (Terminal 1)
```bash
kubectl port-forward svc/spring-boot-app-service 8080:80 -n spring-boot-ns
```

### Basic Curl Tests (Terminal 2)

#### Test 1: Root Endpoint
```bash
curl http://localhost:8080/
```

#### Test 2: Loop with Default Count
```bash
curl http://localhost:8080/loop
```

#### Test 3: Loop with Custom Count
```bash
curl http://localhost:8080/loop?count=10
```

#### Test 4: Health Check
```bash
curl http://localhost:8080/actuator/health
```

### Advanced Curl Testing

#### Test with Response Headers
```bash
curl -i http://localhost:8080/

# Shows: HTTP status, all headers, and body
```

#### Test with Verbose Output (Connection Details)
```bash
curl -v http://localhost:8080/

# Shows: Request/response headers, SSL info, connection details
```

#### Test Different Parameters
```bash
curl http://localhost:8080/loop?count=3
curl http://localhost:8080/loop?count=20
curl http://localhost:8080/loop?count=100
```

#### Sequential Requests (Test Loop)
```bash
# Send 10 sequential requests
for i in {1..10}; do
  echo "=== Request $i ==="
  curl http://localhost:8080/
  echo ""
done
```

#### Concurrent Requests (Load Testing)
```bash
# Send 50 concurrent requests
for i in {1..50}; do
  curl http://localhost:8080/loop?count=5 &
done
wait
```

#### Test with Custom Headers
```bash
# Add custom header
curl -H "X-Custom-Header: test-value" http://localhost:8080/
```

#### Save Response to File
```bash
curl http://localhost:8080/ > response.txt
cat response.txt
```

#### Measure Response Time
```bash
curl -w "Total time: %{time_total}s\n" http://localhost:8080/
```

#### Test All Endpoints Combined
```bash
#!/bin/bash

echo "=== Testing Spring Boot Kubernetes Deployment ==="
echo ""

echo "Test 1: Root Endpoint"
curl http://localhost:8080/
echo ""

echo "Test 2: Loop with Count=5"
curl http://localhost:8080/loop
echo ""

echo "Test 3: Loop with Count=10"
curl http://localhost:8080/loop?count=10
echo ""

echo "Test 4: Health Endpoint"
curl http://localhost:8080/actuator/health
echo ""

echo "All tests completed!"
```

### Monitor Logs While Testing (Terminal 3)
```bash
kubectl logs -f deployment/spring-boot-app -n spring-boot-ns
```

---

## End-to-End Workflow

### Complete Deployment & Testing Checklist

#### Phase 1: Prerequisites (One-time setup)
```bash
# 1. Install all tools
sudo apt-get install openjdk-21-jdk maven docker.io

# 2. Add user to docker group
sudo usermod -aG docker $USER
newgrp docker

# 3. Install Minikube and kubectl
curl -LO https://github.com/kubernetes/minikube/releases/download/latest/minikube-linux-amd64
sudo install minikube-linux-amd64 /usr/local/bin/minikube
curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl

# 4. Verify all installations
java -version
mvn --version
docker --version
minikube version
kubectl version --client
```

#### Phase 2: Build Application
```bash
cd ~/IdeaProjects/kubernetes-rest-app

# 1. Build with Maven
mvn clean package

# 2. Verify JAR created
ls -la target/kubernetes-rest-app-1.0-SNAPSHOT.jar
```

#### Phase 3: Build Docker Image
```bash
# 1. Build Docker image
sudo docker build -t spring-boot-rest-app:1.0 .

# 2. Verify image
docker images | grep spring-boot-rest-app

# 3. Test locally (optional)
sudo docker run -p 8080:8080 spring-boot-rest-app:1.0 &
sleep 5
curl http://localhost:8080/
docker stop $(docker ps -q)
```

#### Phase 4: Setup Kubernetes
```bash
# 1. Start Minikube
minikube start

# 2. Verify cluster
kubectl cluster-info
kubectl get nodes

# 3. Load image into Minikube
minikube image load spring-boot-rest-app:1.0
minikube image ls | grep spring-boot-rest-app
```

#### Phase 5: Deploy to Kubernetes
```bash
# 1. Create namespace
kubectl apply -f k8s-namespace.yaml
kubectl get namespaces

# 2. Deploy application
kubectl apply -f k8s-deployment.yaml -n spring-boot-ns
sleep 10
kubectl get deployment -n spring-boot-ns
kubectl get pods -n spring-boot-ns

# 3. Create service
kubectl apply -f k8s-service.yaml -n spring-boot-ns
kubectl get svc -n spring-boot-ns
```

#### Phase 6: Test Deployment
```bash
# Terminal 1: Port forward
kubectl port-forward svc/spring-boot-app-service 8080:80 -n spring-boot-ns

# Terminal 2: Test endpoints
curl http://localhost:8080/
curl http://localhost:8080/loop?count=10
curl http://localhost:8080/actuator/health

# Terminal 3: View logs
kubectl logs -f deployment/spring-boot-app -n spring-boot-ns
```

#### Phase 7: Monitor & Scale
```bash
# View dashboard
minikube dashboard

# Check pod details
kubectl describe pods -n spring-boot-ns

# Scale replicas
kubectl scale deployment spring-boot-app --replicas=5 -n spring-boot-ns

# Monitor scaling
kubectl get pods -n spring-boot-ns
kubectl get hpa -n spring-boot-ns
```

#### Phase 8: Cleanup (When done)
```bash
# Delete all resources
kubectl delete namespace spring-boot-ns

# Stop Minikube
minikube stop

# Delete Minikube cluster (optional)
minikube delete

# Remove Docker image
docker rmi spring-boot-rest-app:1.0
```

### Quick Troubleshooting During Workflow
```bash
# Problem: Pods not starting
kubectl describe pods -n spring-boot-ns
kubectl get events -n spring-boot-ns

# Problem: Image not found
minikube image load spring-boot-rest-app:1.0

# Problem: Cannot connect
kubectl port-forward svc/spring-boot-app-service 8080:80 -n spring-boot-ns

# Problem: View pod logs
kubectl logs -f <pod-name> -n spring-boot-ns

# Problem: Need pod details
kubectl exec -it <pod-name> -n spring-boot-ns -- /bin/bash
```

---

## Troubleshooting

### Issue: "mvn: command not found"
**Solution**: Install Maven
```bash
sudo apt-get install maven
```

### Issue: "Docker permission denied"
**Solution**: Add user to docker group
```bash
sudo usermod -aG docker $USER
newgrp docker
```

### Issue: "kubectl: command not found"
**Solution**: Install kubectl
```bash
curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl
```

### Issue: "Minikube failed to pull from registry"
**Solution**: Use local image instead
```bash
minikube image load spring-boot-rest-app:1.0
# Deployment will use imagePullPolicy: Never
```

### Issue: "Pods are in pending state"
**Solution**: Check pod events
```bash
kubectl describe pod <pod-name> -n spring-boot-ns
kubectl get events -n spring-boot-ns
```

### Issue: "Connection refused" when testing
**Solution**: Verify port forward is running
```bash
# Terminal 1: Start port forward
kubectl port-forward svc/spring-boot-app-service 8080:80 -n spring-boot-ns

# Terminal 2: Test
curl http://localhost:8080/
```

### Issue: "Image not found" in Minikube
**Solution**: Load image into Minikube
```bash
minikube image load spring-boot-rest-app:1.0
```

### Issue: "Deployment stuck in ImagePullBackOff"
**Solution**: Check if image is loaded
```bash
minikube image ls

# If not loaded:
minikube image load spring-boot-rest-app:1.0
```

---

## Useful Commands Reference

### Maven Commands
```bash
mvn clean                    # Clean build directory
mvn compile                  # Compile source code
mvn test                     # Run tests
mvn package                  # Build JAR
mvn spring-boot:run          # Run application
mvn clean package -DskipTests # Build without tests
```

### Docker Commands
```bash
docker build -t image:tag .  # Build image
docker run -p 8080:8080 image:tag  # Run container
docker ps                    # List containers
docker logs <container-id>   # View logs
docker stop <container-id>   # Stop container
docker rm <container-id>     # Remove container
docker rmi image:tag         # Remove image
```

### Kubernetes Commands
```bash
kubectl get pods -n namespace                    # List pods
kubectl get svc -n namespace                     # List services
kubectl apply -f file.yaml -n namespace          # Apply manifest
kubectl delete -f file.yaml -n namespace         # Delete resource
kubectl logs -f pod-name -n namespace            # View logs
kubectl describe pod pod-name -n namespace       # Pod details
kubectl scale deployment name --replicas=5 -n namespace  # Scale
kubectl port-forward svc/name 8080:80 -n namespace       # Port forward
kubectl exec -it pod-name -n namespace -- /bin/bash      # Shell access
```

### Minikube Commands
```bash
minikube start                       # Start cluster
minikube stop                        # Stop cluster
minikube delete                      # Delete cluster
minikube status                      # Check status
minikube image load image:tag        # Load local image
minikube image ls                    # List images in Minikube
minikube dashboard                   # Open Kubernetes dashboard
minikube logs                        # View Minikube logs
```

---

## Performance Tips

1. **Resource Limits**: Adjust memory/CPU in `k8s-deployment.yaml` based on your needs
2. **Replicas**: Scale replicas based on traffic (see Scale Deployment section)
3. **Health Checks**: Configured with reasonable defaults; adjust if needed
4. **Image Size**: Multi-stage Docker build keeps image size minimal
5. **Caching**: Maven/Docker caches dependencies; clean if issues occur

---

## Support & Documentation

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Docker Documentation](https://docs.docker.com/)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Minikube Documentation](https://minikube.sigs.k8s.io/docs/)

---

## License

This project is open source and available under the MIT License.

---

**Last Updated**: 2026-07-14
