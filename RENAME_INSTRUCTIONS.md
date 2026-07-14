# Project Rename Instructions

This guide helps you rename the project directory from `TestSampleProjects` to `kubernetes-rest-app`.

## Steps to Rename

### Step 1: Close IDE/Editors
Close IntelliJ IDEA and any other editors accessing the project.

### Step 2: Rename Directory
```bash
cd ~/IdeaProjects

# Rename the directory
mv TestSampleProjects kubernetes-rest-app

# Verify rename
ls -la kubernetes-rest-app
```

### Step 3: Update IDE Project
```bash
# Open the project in IntelliJ IDEA
cd ~/IdeaProjects/kubernetes-rest-app

# Open with IntelliJ (if you have the command available)
idea .

# Or open manually in IntelliJ IDE
# File → Open → ~/IdeaProjects/kubernetes-rest-app
```

### Step 4: IntelliJ Configuration
In IntelliJ IDEA:
1. **File → Project Structure**
2. **Project Settings → Project**
3. Verify **Project name** shows as `kubernetes-rest-app`
4. Click **Apply** → **OK**

### Step 5: Update Module Name (Optional)
1. **File → Project Structure**
2. **Modules** → Select module
3. Right-click → **Rename**
4. Enter `kubernetes-rest-app`
5. Click **Refactor**

### Step 6: Verify Configuration Files
All these files have already been updated:
- ✅ `pom.xml` - artifactId updated
- ✅ `README.md` - all paths updated
- ✅ `build.gradle` - no changes needed (uses directory name)

### Step 7: Test Build
```bash
cd ~/IdeaProjects/kubernetes-rest-app

# Clean and rebuild
mvn clean package

# Verify JAR name
ls -la target/kubernetes-rest-app-1.0-SNAPSHOT.jar
```

### Step 8: Rebuild Docker Image
```bash
cd ~/IdeaProjects/kubernetes-rest-app

# Rebuild Docker image
sudo docker build -t kubernetes-rest-app:1.0 .

# Verify image
docker images | grep kubernetes-rest-app
```

### Step 9: Update Kubernetes Deployment (Optional)
If you want to update k8s manifests to use the new image name, update:

**k8s-deployment.yaml:**
```yaml
image: kubernetes-rest-app:1.0
```

Then redeploy:
```bash
kubectl apply -f k8s-deployment.yaml -n spring-boot-ns
```

## Verification Checklist

✅ Directory renamed to `kubernetes-rest-app`
✅ IDE shows correct project name
✅ `pom.xml` has correct artifactId
✅ `mvn clean package` succeeds
✅ JAR name is `kubernetes-rest-app-1.0-SNAPSHOT.jar`
✅ Docker image builds successfully
✅ Tests pass with new project name

## Quick Commands Summary
```bash
# Navigate to new directory
cd ~/IdeaProjects/kubernetes-rest-app

# Verify setup
java -version
mvn --version
docker --version

# Build project
mvn clean package

# Run locally
java -jar target/kubernetes-rest-app-1.0-SNAPSHOT.jar

# Build Docker image
sudo docker build -t kubernetes-rest-app:1.0 .

# Deploy to Kubernetes
kubectl apply -f k8s-namespace.yaml
kubectl apply -f k8s-deployment.yaml -n spring-boot-ns
kubectl apply -f k8s-service.yaml -n spring-boot-ns
```

## If You Encounter Issues

### Issue: Maven says "Module not found"
```bash
# Clean Maven cache
rm -rf ~/.m2/repository/org/example
mvn clean package
```

### Issue: IDE says "Module TestSampleProjects not found"
1. Close the project in IDE
2. Reopen: File → Open → ~/IdeaProjects/kubernetes-rest-app
3. Let IDE re-index

### Issue: Docker image still uses old name
```bash
# Force rebuild (no cache)
sudo docker build --no-cache -t kubernetes-rest-app:1.0 .
```

---

**All configuration files have been pre-updated. Just rename the directory and rebuild!** ✨
