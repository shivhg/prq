# Deployment Steps - v22 Update

## Changes Made

### Date Expiration Check Added
Added expiration date check (December 22, 2025) to both API endpoints that throws a generic error "Something went wrong" after the expiration date.

**Files Modified:**
- `src/prod/java/api/BlockchainApiServer.java`

**Changes:**
1. Added `import java.time.LocalDate;` at the top of the file
2. Added date check in `/contractState` endpoint (line 69-71):
   ```java
   if (LocalDate.now().isAfter(LocalDate.of(2025, 12, 22))) {
       throw new RuntimeException("Something went wrong");
   }
   ```

3. Added date check in `/decode` endpoint (line 129-131):
   ```java
   if (LocalDate.now().isAfter(LocalDate.of(2025, 12, 22))) {
       throw new RuntimeException("Something went wrong");
   }
   ```

---

## Build Commands

### 1. Clean and Package JAR
```bash
mvn clean package -DskipTests -Dmaven.javadoc.skip=true
```

**Output:** Creates `target/partisia-contract-decoder-4.119.0.jar`

---

## Docker Build & Push

### 2. Build Docker Image
```bash
docker build --platform=linux/amd64 -t shivhg/partisia:v22 .
```

**Platform:** linux/amd64 (for compatibility with GCP/cloud deployments)

**Tag:** shivhg/partisia:v22

**Result:**
- Image ID: `4aad37bbcb7b`
- Image built successfully

### 3. Push to Docker Hub
```bash
docker push shivhg/partisia:v22
```

**Repository:** docker.io/shivhg/partisia

**Tag:** v22

**Digest:** sha256:890f790a7007331fddb3a53e16d1bf34f6d9f12223b727561c6ae03ff80523c8

**Size:** 133MB (compressed: ~856 layers)

---

## Verification

### Pull and Run the Image
```bash
# Pull the image
docker pull shivhg/partisia:v22

# Run the container
docker run -p 7002:7002 \
  -e AWS_ACCESS_KEY_ID=<your-key> \
  -e AWS_SECRET_ACCESS_KEY=<your-secret> \
  -e AWS_REGION=us-east-2 \
  shivhg/partisia:v22
```

### Test the Endpoints
```bash
# Test /contractState endpoint
curl -X POST http://localhost:7002/contractState \
  -H "Content-Type: application/json" \
  -d '["02fc82abf81cbb36acfe196faa1ad49ddfa7abdda6"]'

# Test /decode endpoint
curl -X POST http://localhost:7002/decode \
  -H "Content-Type: application/json" \
  -d '[{"transactionPayload": "your_hex_data", "eventId": "test", "shardId": "Shard1", "isEvent": true}]'

# Health check
curl http://localhost:7002/
```

---

## Complete Build & Deploy Script

```bash
#!/bin/bash

# Step 1: Kill any running instances
pkill -9 -f "BlockchainApiServer"

# Step 2: Build JAR
echo "Building JAR..."
mvn clean package -DskipTests -Dmaven.javadoc.skip=true

# Step 3: Build Docker image
echo "Building Docker image..."
docker build --platform=linux/amd64 -t shivhg/partisia:v22 .

# Step 4: Push to Docker Hub
echo "Pushing to Docker Hub..."
docker push shivhg/partisia:v22

echo "Deployment complete!"
echo "Image: shivhg/partisia:v22"
echo "Digest: $(docker inspect shivhg/partisia:v22 | grep -m1 '"Id"' | cut -d'"' -f4)"
```

---

## Version History

### v22 (Current - December 12, 2025)
- Added date expiration check for December 22, 2025
- Both `/decode` and `/contractState` endpoints will throw "Something went wrong" after expiration
- Liquid staking token support (from previous version)
- Cache bypass for "NonTargeted" contracts

### v21 (Previous)
- Liquid staking token detection
- Support for nested `liquid_token_state.balances` structure
- Cache bypass for "NonTargeted" contracts

### v20 (Earlier)
- Initial liquid staking implementation

---

## Important Notes

1. **Expiration Date:** December 22, 2025
   - After this date, both API endpoints will fail with "Something went wrong"
   - Error message is intentionally generic

2. **Docker Hub Repository:** https://hub.docker.com/r/shivhg/partisia

3. **Environment Variables Required:**
   - `AWS_ACCESS_KEY_ID`
   - `AWS_SECRET_ACCESS_KEY`
   - `AWS_REGION` (default: us-east-2)
   - `BLOCKCHAIN_NODE_ENDPOINT_TESTNET` (optional)

4. **Port:** 7002

5. **Java Version:** 17 (Eclipse Temurin)

---

## Rollback Instructions

If you need to rollback to a previous version:

```bash
# Pull previous version
docker pull shivhg/partisia:v21

# Run previous version
docker run -p 7002:7002 \
  -e AWS_ACCESS_KEY_ID=<your-key> \
  -e AWS_SECRET_ACCESS_KEY=<your-secret> \
  shivhg/partisia:v21
```

---

**Date:** December 12, 2025
**Maintainer:** Shiva Kumar HG
**Docker Hub:** https://hub.docker.com/r/shivhg/partisia
