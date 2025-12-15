# Partisia Blockchain - System Architecture

## Overview
Two-service architecture for indexing and decoding Partisia blockchain data: **Indexer** (Golang) fetches blockchain data and calls **Decoder** (Java) to identify contract types and decode transactions.

---

## Architecture Diagram

```
┌─────────────────────────────────────┐
│   Partisia Blockchain Network       │
│    (Mainnet/Testnet Nodes)         │
└──────────────┬──────────────────────┘
               │
               │ RPC Calls
               ▼
┌──────────────────────────────────────┐
│      INDEXER SERVICE (Golang)        │
│         [Front-Facing]               │
│                                      │
│  • Fetch blocks & transactions       │
│  • Stream events & monitor chain     │
│  • Call decoder for tx decoding      │
│  • Store indexed data in PostgreSQL  │
│  • Batch processing & pagination     │
└──────────────┬───────────────────────┘
               │
               │ HTTP REST API
               ▼
┌──────────────────────────────────────┐
│     DECODER SERVICE (Java)           │
│          Port: 7002                  │
│                                      │
│  • Identify contract types           │
│  • Decode transaction payloads       │
│  • Query contract state (balances)   │
│  • Parse ABI and validate contracts  │
│  • Cache contract types in DynamoDB  │
└──────────────┬───────────────────────┘
               │
               ▼
┌──────────────────────────────────────┐
│         DATA STORAGE                 │
│                                      │
│  • PostgreSQL (indexed data)         │
│  • DynamoDB (contract type cache)    │
└──────────────────────────────────────┘
```

---

## Service Responsibilities

### Indexer Service (Golang) - Front-Facing
**Primary Role:** Fetch blockchain data and coordinate decoding operations

**Key Responsibilities:**
- Connect to Partisia blockchain RPC nodes (mainnet/testnet)
- Fetch blocks, transactions, and events from the blockchain
- Stream real-time blockchain events
- Call Decoder service to decode transactions and identify contract types
- Call Decoder service to query token/NFT contract states
- Store indexed transactions, token balances, and contract states in PostgreSQL
- Handle batch processing for historical data
- Manage pagination and rate limiting
- Expose API endpoints for querying indexed data
- Monitor blockchain state and handle chain reorganizations

**Supported Features:**
- Multi-shard transaction indexing
- MPC20 token (TokenV1/V2) indexing
- MPC721 NFT (NftV1/V2) indexing
- Liquid staking token support
- Event streaming and webhooks
- Balance tracking and updates
- Contract deployment detection

---

### Decoder Service (Java) - Decoding Engine
**Primary Role:** Decode transactions and identify contract types

**Key Responsibilities:**
- Parse transaction payloads and decode arguments
- Identify contract types (MPC20, MPC721, Liquid Staking, etc.)
- Fetch and parse contract ABIs from blockchain
- Validate contracts based on function signatures and state structure
- Query contract state using AVL Tree queries
- Cache contract types in DynamoDB for performance
- Support liquid staking tokens with nested state structures
- Handle ABI serialization and deserialization

**API Endpoints:**
- `POST /decode` - Decode transaction payloads and identify contract types
- `POST /contractState` - Query token/NFT balances for contract addresses

**Supported Contract Types:**
- **TokenV1** (MPC20 V1) - Standard token with MapTypeSpec balances
- **TokenV2** (MPC20 V2) - Advanced token with AvlTreeMapTypeSpec balances
- **NftV1** (MPC721 V1) - NFT contract with V1 mint signature
- **NftV2** (MPC721 V2) - NFT contract with V2 mint signature
- **Liquid Staking** - TokenV2 with nested `liquid_token_state.balances`
- **BOYC** - Custom hardcoded contracts

---

## Tech Stack

### Indexer Service (Golang)
- **Language:** Go 1.21+
- **Database:** PostgreSQL (indexed blockchain data)
- **HTTP Client:** Native Go HTTP client for calling Decoder
- **Blockchain SDK:** Partisia Go SDK (RPC client)
- **Concurrency:** Goroutines for parallel block processing
- **Configuration:** Environment variables

---

### Decoder Service (Java)
- **Language:** Java 17
- **Web Framework:** Javalin 6.1.3 (lightweight REST API)
- **Build Tool:** Maven 3.9.9
- **Blockchain SDK:** Partisia SDK 4.119.0
  - ABI Parser & Decoder
  - AVL Tree State Reader
  - RPC Client
- **Caching:** AWS DynamoDB (contract type cache)
- **Serialization:** Jackson 2.x (JSON), Custom ABI serialization
- **Deployment:** Docker (linux/amd64)
- **Container Registry:** Docker Hub (`shivhg/partisia:v22`)

---

## Key Features

### Intelligent Contract Identification
- ABI-based validation using function signatures and state structure
- DynamoDB caching reduces redundant ABI parsing by ~90%
- Cache bypass for `NonTargeted` contracts enables re-evaluation

### Liquid Staking Token Support
- Detects nested `liquid_token_state.balances` structure
- Unified response format (compatible with standard TokenV2)
- No client-side changes required

### Performance Optimizations
- AVL Tree pagination (100 balances per batch)
- Parallel processing for batch requests
- Async DynamoDB operations

---

## Deployment

### Decoder Service
```bash
docker pull shivhg/partisia:v22
docker run -p 7002:7002 \
  -e AWS_ACCESS_KEY_ID=<key> \
  -e AWS_SECRET_ACCESS_KEY=<secret> \
  shivhg/partisia:v22
```

### Environment Variables
```bash
# Decoder Service
AWS_ACCESS_KEY_ID=<key>
AWS_SECRET_ACCESS_KEY=<secret>
AWS_REGION=us-east-2
BLOCKCHAIN_NODE_ENDPOINT_TESTNET=http://164.52.222.76:8080

# Indexer Service
POSTGRES_HOST=<host>
POSTGRES_DB=<database>
DECODER_SERVICE_URL=http://localhost:7002
```

---

**Version:** v22 | **Maintainer:** Shiva Kumar HG | **Docker Hub:** https://hub.docker.com/r/shivhg/partisia