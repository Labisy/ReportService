# Reporting Service

A backend service for importing, storing, searching, and reporting on financial operations. Built with Java 21, Spring Boot, and jOOQ (no JPA/Hibernate), designed for high-throughput operational data with monthly partitioning, flexible dynamic search, and audit history tracking.

## Overview

The system ingests financial operations from external files, stores them in a partitioned PostgreSQL schema, allows flexible multi-field search and filtering via REST API, tracks every change through an audit history table, and supports generating reports over selected operations with their own lifecycle history.

## Tech Stack

| Category | Technology |
|---|---|
| Language / Platform | Java 21, Spring Boot 3 |
| Database access | jOOQ (type-safe SQL, no JPA/Hibernate) |
| Database | PostgreSQL 16 (RANGE partitioning, JSONB) |
| Schema migrations | Liquibase (YAML changelogs) |
| DTO mapping | MapStruct |
| Security | Spring Security (HTTP Basic) |
| Validation | Jakarta Bean Validation (custom cross-field constraints) |
| Logging | Logback + Logstash JSON encoder |
| Testing | JUnit 5, Mockito, AssertJ, Testcontainers |
| Build | Gradle (Kotlin DSL) |

## Domain Model

The database is organized around five core entities, all managed through Liquibase changelogs.

### import_files

Tracks every file uploaded for processing (source system, status, error details).

| Column | Type | Description |
|---|---|---|
| id | BIGSERIAL | Primary key |
| file_name | VARCHAR(255) | Original file name |
| source_type | VARCHAR(30) | Source system identifier |
| status | VARCHAR(20) | RECEIVED / PROCESSING / DONE / FAILED |
| records_count | INTEGER | Number of records parsed |
| error_message | TEXT | Error details if processing failed |
| received_at / processed_at | TIMESTAMP | Ingestion timestamps |

### operations

Core transactional table, partitioned monthly by `operation_date` for scalability under high-volume workloads.

| Column | Type | Description |
|---|---|---|
| id | BIGSERIAL | Primary key (composite with operation_date) |
| external_id | VARCHAR(100) | External operation identifier |
| import_file_id | BIGINT | Reference to the source import file |
| operation_type | VARCHAR(30) | Operation type (e.g. CARD_PAYMENT, TRANSFER) |
| category | VARCHAR(50) | Operation category |
| amount | NUMERIC(15,2) | Operation amount |
| currency | VARCHAR(3) | ISO currency code (default RUB) |
| status | VARCHAR(20) | NEW / PROCESSING / DONE / FAILED |
| payload | JSONB | Arbitrary source-specific data (merchant, card mask, etc.) |
| operation_date | TIMESTAMP | Partition key |
| created_at / updated_at | TIMESTAMP | Audit timestamps |

### operation_history

Field-level audit trail for every change made to an operation, partitioned monthly by `changed_at`.

| Column | Type | Description |
|---|---|---|
| operation_id | BIGINT | Reference to the changed operation |
| changed_field | VARCHAR(50) | Name of the modified field |
| old_value / new_value | TEXT | Values before and after the change |
| changed_by | VARCHAR(100) | Actor who made the change |
| change_reason | VARCHAR(255) | Optional justification |
| changed_at | TIMESTAMP | Partition key |

### reports

Represents a generated report over a period of operations.

| Column | Type | Description |
|---|---|---|
| id | BIGSERIAL | Primary key |
| name | VARCHAR(255) | Report name |
| report_type | VARCHAR(30) | Report type/template |
| status | VARCHAR(20) | NEW / GENERATING / DONE / FAILED |
| period_from / period_to | TIMESTAMP | Reporting period |
| file_path | VARCHAR(500) | Path to the generated file |
| created_by | VARCHAR(100) | Author |

### report_operations / report_history

Link tables connecting reports to individual operations and tracking status changes of a report over time (`old_status` -> `new_status`, actor, timestamp, JSONB details).

## Architecture

- **Controller layer** — REST endpoints for retrieving single and paginated operation search results.
- **Service layer** — business logic, orchestration, exception translation.
- **Condition Builder** — dynamically composes jOOQ `Condition` objects from all optional search fields.
- **Sort Mapper** — whitelist-based mapping of Spring `Sort` properties to jOOQ fields (prevents SQL injection via arbitrary sort keys).
- **Mapper** — MapStruct-based conversion between jOOQ records and API DTOs, including `JSONB` <-> `String` handling.
- **Repository** — builds and executes paginated, filtered, sorted queries against partitioned tables.

## Key Features

- **Dynamic multi-field search**: every column in `operations` can optionally be used as a search filter; unset fields are simply ignored.
- **Amount range search**: a dedicated `amountSearchType` enum (`EQUAL`, `GREATER`, `GREATER_OR_EQUAL`, `LESS`, `LESS_OR_EQUAL`) drives comparison logic against the `amount` field.
- **Pagination and sorting**: implemented through Spring Data's `Pageable`/`Sort`, safely mapped to jOOQ fields via an explicit whitelist.
- **Cross-field validation**: `amount` and `amountSearchType` must be provided together, enforced via a custom Jakarta Bean Validation class-level constraint.
- **Monthly table partitioning**: both `operations` and `operation_history` are partitioned by date range, with a PL/pgSQL function to provision new partitions automatically.
- **Audit trail**: every mutation to an operation is expected to produce a corresponding `operation_history` record.

Personal pet project. No license specified (All Rights Reserved by default).
