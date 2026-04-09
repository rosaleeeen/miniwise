# 💸 miniwise: a fintech-inspired idempotent money transfer backend 🏦🏧

**a spring boot money movement engine with idempotent transfers, transactional processing, and double-entry ledger logic!**  
> a compact backend project inspired by the kinds of reliability problems that show up in real fintech systems: retries, atomicity, auditability, and keeping balances correct under failure.

## features:
- `POST /api/v1/transfers`: creates a transfer using an `Idempotency-Key` header.
- safe retry handling: repeated requests with the same idempotency key return the original result instead of creating duplicates.
- double-entry ledger records keep posted transfers balanced and traceable.
- transactional processing helps prevent half-completed money movement.
- `GET /api/v1/transfers/{txnId}`: fetches stored transfer details.
- `GET /api/v1/accounts/{accountId}/entries`: returns ledger entries for an account.

## why i built it:
money movement looks simple until correctness starts to matter. this project was my way of building around the backend problems that make payments systems interesting:
- preserving consistency under retries
- treating transfers as auditable events, not just balance mutations
- designing APIs that behave safely when networks are unreliable
- modelling money movement with ledger discipline instead of ad hoc updates

## core ideas:
_idempotency:_ \
 in real systems, clients retry, requests time out, and duplicate money movement is not an acceptable failure mode. with this project, clients send an `Idempotency-Key` with transfer requests: if the same request is retried, miniwise returns the original result instead of creating a second transfer.

_double-entry accounting:_ \
 each posted transfer creates ledger entries that sum to zero. money is moved between accounts in a way that stays explainable and auditable.

_atomic updates:_ \
 a transfer should either happen fully or not happen at all. this includes creating the transaction, writing ledger entries, updating balances, and finalising status in one consistent flow.

## prereqs:
- java 21
- postgresql
- docker, if using containerised local setup

## tech stack:
| area | choice |
|---|---|
| language | java |
| framework | spring boot |
| database | postgresql |
| migrations | flyway |
| build tool | gradle |
| testing | junit / integration tests |
| containers | docker / docker compose |

## example request:
_request:_
```bash
curl -X POST "http://localhost:8080/api/v1/transfers" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 123e4567-e89b-12d3-a456-426614174000" \
  -d '{
    "senderAccountId": "11111111-1111-1111-1111-111111111111",
    "receiverAccountId": "22222222-2222-2222-2222-222222222222",
    "amountMinor": 5000
  }'
```
_output:_ 
```JSON
{
  "transactionId": "7a6d6d8a-8d57-4c0b-bc17-7f3b5e93c6d8",
  "status": "POSTED",
  "amountMinor": 5000
}
```

## data model:
miniwise is centred around a few main pieces:
- accounts: balance-holding entities
- transactions: money movement events
- entries: ledger lines linked to a transaction
- transfer details: sender, receiver, and amount metadata
this structure keeps transfer history easier to inspect, reason about, and extend than a design that only updates balances directly.

## safety checks
a few invariants this project tries to protect:
- repeated requests should not duplicate transfers
- ledger entries for a transaction should balance
- balances should stay consistent with ledger history
- invalid requests should fail clearly
- transfers should not get stuck half-complete

## future ideas:
- fees and internal platform accounts
- reversals / pending transaction flows
- stronger concurrency protection
- multi-currency support
- auth and rate limiting
- richer account statements
