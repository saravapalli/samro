# API Spec for Event Agent MVP

## Overview

Build a REST API for an event planning and business matching system using **Aurora MySQL**, **Spring Boot 4.x**, and **JdbcTemplate** for data access. Spring Boot 4 enables **Spring AI 2.x** integration for agentic APIs.

### Contents

- [General Rules](#general-rules)
- [1. User APIs](#1-user-apis)
- [2. Event Type APIs](#2-event-type-apis)
- [3. Business Type APIs](#3-business-type-apis)
- [4. Event Type to Business Type Mapping APIs](#4-event-type-to-business-type-mapping-apis)
- [5. Event APIs](#5-event-apis)
- [6. Event Requirement APIs](#6-event-requirement-apis)
- [7. Business APIs](#7-business-apis)
- [8. Business Pricing APIs](#8-business-pricing-apis)
- [9. Business Member APIs](#9-business-member-apis)
- [10. Match APIs](#10-match-apis)
- [11. Lead APIs](#11-lead-apis)
- [12. Planning Helper APIs](#12-planning-helper-apis)
- [13. Search / Query APIs](#13-search--query-apis-for-agent-use)
- [14. Status Enums](#14-recommended-status-enums)
- [15. Service Layer](#15-service-layer-expectations)
- [16. Domain Model / DTO Guidance](#16-domain-model--dto-guidance-jdbctemplate)
- [17. Matching Logic](#17-matching-logic-for-mvp)
- [18. Technical Requirements](#18-technical-requirements-jdbctemplate)
- [19. Cursor Prompt](#19-cursor-prompt)

### Domain Entities

- `user`
- `event_type`
- `business_type`
- `event_type_business_type`
- `event`
- `event_metadata`
- `event_requirement`
- `event_requirement_metadata`
- `business`
- `business_metadata`
- `business_member`
- `business_pricing`
- `business_pricing_metadata`
- `match_result`
- `lead`

---

## General Rules

- Use **JSON** for all request/response bodies
- Use **`id`** as `Long`
- All timestamps must be **ISO-8601** strings
- Return standard HTTP status codes:
  - **200** — Success (GET, PUT, PATCH)
  - **201** — Created (POST that creates a resource)
  - **204** — No Content (DELETE)
  - **400** — Validation errors
  - **404** — Missing resources
  - **500** — Server errors

### Error Response Format

On 4xx/5xx, return a consistent error body:

```json
{
  "error": "Human-readable message",
  "code": "VALIDATION_ERROR",
  "details": []
}
```

- `details` is optional (e.g. field-level validation errors)

---

## Base URL

```
/api/v1
```

---

## 1. User APIs

### Create User

`POST /users`

**Request:**

```json
{
  "name": "Sravan",
  "email": "sravan@example.com",
  "password": "secret",
  "userType": "customer",
  "location": "Jersey City"
}
```

> **Note:** Hash the password server-side before storing; never return `password` in responses.

**Response (201):**

```json
{
  "id": 1,
  "name": "Sravan",
  "email": "sravan@example.com",
  "userType": "customer",
  "status": "active",
  "location": "Jersey City",
  "createdAt": "2026-03-24T01:00:00Z"
}
```

### Get User

`GET /users/{userId}`

### List Users

`GET /users`

**Optional query params:**

- `userType`
- `status`

---

## 2. Event Type APIs

### List Event Types

`GET /event-types`

**Response:**

```json
[
  {
    "id": 1,
    "name": "birthday",
    "description": "Birthday celebration"
  }
]
```

### Create Event Type

`POST /event-types`

**Request:**

```json
{
  "name": "birthday",
  "description": "Birthday celebration"
}
```

**Response (201):**

```json
{
  "id": 1,
  "name": "birthday",
  "description": "Birthday celebration"
}
```

---

## 3. Business Type APIs

### List Business Types

`GET /business-types`

**Response:** Array of business types, same shape as Create response.

### Create Business Type

`POST /business-types`

**Request:**

```json
{
  "name": "cake",
  "description": "Cake vendor"
}
```

**Response (201):**

```json
{
  "id": 2,
  "name": "cake",
  "description": "Cake vendor"
}
```

---

## 4. Event Type to Business Type Mapping APIs

### Create Mapping

`POST /event-type-business-types`

**Request:**

```json
{
  "eventTypeId": 1,
  "businessTypeId": 2,
  "isRequired": true,
  "priorityWeight": 5
}
```

**Response (201):**

```json
{
  "id": 1,
  "eventTypeId": 1,
  "businessTypeId": 2,
  "isRequired": true,
  "priorityWeight": 5
}
```

### List Business Types for Event Type

`GET /event-types/{eventTypeId}/business-types`

**Response:**

```json
[
  {
    "businessTypeId": 2,
    "businessTypeName": "cake",
    "isRequired": true,
    "priorityWeight": 5
  }
]
```

---

## 5. Event APIs

### Create Event

`POST /events`

**Request:**

```json
{
  "userId": 1,
  "eventTypeId": 1,
  "title": "Aarav Birthday",
  "location": "Jersey City",
  "budget": 3000,
  "guestCount": 25,
  "eventDate": "2026-05-10",
  "status": "draft",
  "metadata": [
    { "key": "theme", "value": "spiderman" },
    { "key": "indoor", "value": "true" },
    { "key": "age_group", "value": "kids" }
  ]
}
```

> **Behavior:** Insert into `event`, then insert metadata rows into `event_metadata`.

**Response (201):**

```json
{
  "id": 101,
  "userId": 1,
  "eventTypeId": 1,
  "title": "Aarav Birthday",
  "location": "Jersey City",
  "budget": 3000,
  "guestCount": 25,
  "eventDate": "2026-05-10",
  "status": "draft",
  "metadata": [
    { "key": "theme", "value": "spiderman" },
    { "key": "indoor", "value": "true" },
    { "key": "age_group", "value": "kids" }
  ]
}
```

### Get Event

`GET /events/{eventId}`

Returns the same shape as Create/Update (event with `metadata` array). Include `requirements` array when applicable.

**Response (200):**

```json
{
  "id": 101,
  "userId": 1,
  "eventTypeId": 1,
  "title": "Aarav Birthday",
  "location": "Jersey City",
  "budget": 3000,
  "guestCount": 25,
  "eventDate": "2026-05-10",
  "status": "draft",
  "metadata": [
    { "key": "theme", "value": "spiderman" }
  ],
  "requirements": [
    {
      "id": 1001,
      "businessTypeId": 2,
      "title": "Birthday Cake",
      "budgetAllocated": 150,
      "status": "open"
    }
  ]
}
```

### List Events for User

`GET /users/{userId}/events`

### Update Event

`PUT /events/{eventId}`

**Request:**

```json
{
  "title": "Aarav 8th Birthday",
  "location": "Jersey City",
  "budget": 3500,
  "guestCount": 30,
  "eventDate": "2026-05-11",
  "status": "planning",
  "metadata": [
    { "key": "theme", "value": "spiderman" },
    { "key": "venue_type", "value": "indoor" }
  ]
}
```

> **Behavior:** Update main event row, then replace existing metadata rows with supplied metadata. `userId` and `eventTypeId` are immutable and cannot be changed via update.

### Delete Event

`DELETE /events/{eventId}`

---

## 6. Event Requirement APIs

### Create Event Requirement

`POST /events/{eventId}/requirements`

**Request:**

```json
{
  "businessTypeId": 2,
  "title": "Birthday Cake",
  "budgetAllocated": 150,
  "status": "open",
  "metadata": [
    { "key": "flavor", "value": "chocolate" },
    { "key": "serves", "value": "30" },
    { "key": "theme", "value": "spiderman" }
  ]
}
```

> **Behavior:** Insert into `event_requirement`, then insert rows into `event_requirement_metadata`.

**Response (201):**

```json
{
  "id": 1001,
  "eventId": 101,
  "businessTypeId": 2,
  "title": "Birthday Cake",
  "budgetAllocated": 150,
  "status": "open",
  "metadata": [
    { "key": "flavor", "value": "chocolate" },
    { "key": "serves", "value": "30" },
    { "key": "theme", "value": "spiderman" }
  ]
}
```

### List Event Requirements

`GET /events/{eventId}/requirements`

### Get Event Requirement

`GET /requirements/{requirementId}`

### Update Event Requirement

`PUT /requirements/{requirementId}`

**Request:** Same shape as Create (omit `eventId`; it is immutable):

```json
{
  "businessTypeId": 2,
  "title": "Birthday Cake",
  "budgetAllocated": 200,
  "status": "open",
  "metadata": [
    { "key": "flavor", "value": "vanilla" }
  ]
}
```

> **Behavior:** Update requirement row, then replace metadata rows.

### Delete Event Requirement

`DELETE /requirements/{requirementId}`

---

## 7. Business APIs

### Create Business

`POST /businesses`

**Request:**

```json
{
  "businessTypeId": 2,
  "name": "Sweet Cakes",
  "description": "Custom birthday cakes",
  "location": "Jersey City",
  "rating": 4.7,
  "metadata": [
    { "key": "eggless_available", "value": "true" },
    { "key": "delivery_available", "value": "true" },
    { "key": "theme_specialty", "value": "kids" }
  ]
}
```

> **Behavior:** Insert into `business`, then insert into `business_metadata`.

**Response (201):**

```json
{
  "id": 501,
  "businessTypeId": 2,
  "name": "Sweet Cakes",
  "description": "Custom birthday cakes",
  "location": "Jersey City",
  "rating": 4.7,
  "metadata": [
    { "key": "eggless_available", "value": "true" },
    { "key": "delivery_available", "value": "true" },
    { "key": "theme_specialty", "value": "kids" }
  ]
}
```

### Get Business

`GET /businesses/{businessId}`

### List Businesses

`GET /businesses`

**Optional query params:**

- `businessTypeId`
- `location`
- `minRating`

### Update Business

`PUT /businesses/{businessId}`

**Request:** Same shape as Create (omit `businessTypeId`; it is immutable):

```json
{
  "name": "Sweet Cakes NJ",
  "description": "Custom birthday cakes in North Jersey",
  "location": "Jersey City",
  "rating": 4.8,
  "metadata": [
    { "key": "eggless_available", "value": "true" }
  ]
}
```

### Delete Business

`DELETE /businesses/{businessId}`

---

## 8. Business Pricing APIs

### Add Pricing to Business

`POST /businesses/{businessId}/pricing`

**Request:**

```json
{
  "pricingModel": "fixed",
  "currency": "USD",
  "basePrice": 120,
  "pricePerUnit": null,
  "minPrice": 100,
  "maxPrice": 250,
  "metadata": [
    { "key": "delivery_fee", "value": "20" },
    { "key": "min_notice_days", "value": "3" }
  ]
}
```

**Response (201):**

```json
{
  "id": 2001,
  "pricingModel": "fixed",
  "currency": "USD",
  "basePrice": 120,
  "pricePerUnit": null,
  "minPrice": 100,
  "maxPrice": 250,
  "metadata": [
    { "key": "delivery_fee", "value": "20" },
    { "key": "min_notice_days", "value": "3" }
  ]
}
```

### List Business Pricing

`GET /businesses/{businessId}/pricing`

### Update Business Pricing

`PUT /business-pricing/{pricingId}`

**Request:** Same shape as Add Pricing (pricingModel, currency, basePrice, pricePerUnit, minPrice, maxPrice, metadata).

### Delete Business Pricing

`DELETE /business-pricing/{pricingId}`

---

## 9. Business Member APIs

### Add User to Business

`POST /businesses/{businessId}/members`

**Request:**

```json
{
  "userId": 5,
  "role": "owner"
}
```

**Response (201):**

```json
{
  "id": 1,
  "businessId": 501,
  "userId": 5,
  "role": "owner"
}
```

### List Business Members

`GET /businesses/{businessId}/members`

### Remove Business Member

`DELETE /businesses/{businessId}/members/{userId}`

---

## 10. Match APIs

### Generate Matches for Requirement

`POST /requirements/{requirementId}/matches/generate`

**Purpose:** Generate `match_result` rows for one requirement.

> **Behavior:**
> - Load requirement
> - Load parent event
> - Load requirement metadata
> - Find businesses with same `business_type_id`
> - Filter by location if available
> - Filter by budget if possible using `business_pricing.min_price`
> - Optionally score by metadata similarity
> - Save top matches into `match_result`

**Request:**

```json
{
  "limit": 10
}
```

**Response:**

```json
{
  "requirementId": 1001,
  "matches": [
    {
      "id": 9001,
      "businessId": 501,
      "businessName": "Sweet Cakes",
      "matchScore": 0.93,
      "estimatedPrice": 140,
      "reasoning": "Fits cake budget and supports custom kids themes",
      "status": "suggested"
    }
  ]
}
```

### List Matches for Requirement

`GET /requirements/{requirementId}/matches`

### List Matches for Event

`GET /events/{eventId}/matches`

### Update Match Status

`PATCH /matches/{matchId}`

**Request:**

```json
{
  "status": "viewed"
}
```

**Allowed statuses:**

- `suggested`
- `viewed`
- `shortlisted`
- `rejected`

---

## 11. Lead APIs

### Create Lead from Match

`POST /matches/{matchId}/lead`

> **Behavior:** Load match, then create lead using:
> - `event_id`
> - `event_requirement_id`
> - `business_id`
> - `user_id` from parent event
> - Initial status = `sent`

**Request:**

```json
{
  "message": "Hi, I need a Spiderman-themed cake for 30 kids on May 10."
}
```

**Response:**

```json
{
  "id": 7001,
  "eventId": 101,
  "eventRequirementId": 1001,
  "businessId": 501,
  "userId": 1,
  "status": "sent",
  "message": "Hi, I need a Spiderman-themed cake for 30 kids on May 10."
}
```

### Create Lead Directly

`POST /leads`

**Request:** `eventRequirementId` is optional (e.g. for general inquiries not tied to a requirement).

```json
{
  "eventId": 101,
  "eventRequirementId": 1001,
  "businessId": 501,
  "userId": 1,
  "message": "Interested in discussing options"
}
```

**Response (201):**

```json
{
  "id": 7001,
  "eventId": 101,
  "eventRequirementId": 1001,
  "businessId": 501,
  "userId": 1,
  "status": "sent",
  "message": "Interested in discussing options"
}
```

### Get Lead

`GET /leads/{leadId}`

### List Leads for Event

`GET /events/{eventId}/leads`

### List Leads for Business

`GET /businesses/{businessId}/leads`

### Update Lead Status

`PATCH /leads/{leadId}`

**Request:**

```json
{
  "status": "responded"
}
```

**Allowed statuses:**

- `sent`
- `viewed`
- `responded`
- `booked`
- `closed`

---

## 12. Planning Helper APIs

### Get Suggested Requirement Types for Event Type

`GET /events/{eventId}/suggested-business-types`

> **Behavior:** Read event's `event_type_id`, return mapped business types from `event_type_business_type`.

**Response:**

```json
[
  {
    "businessTypeId": 2,
    "businessTypeName": "cake",
    "isRequired": true,
    "priorityWeight": 5
  },
  {
    "businessTypeId": 3,
    "businessTypeName": "decoration",
    "isRequired": true,
    "priorityWeight": 4
  }
]
```

### Auto-Create Default Requirements for Event

`POST /events/{eventId}/requirements/auto-generate`

> **Behavior:** Look up all business types mapped to event type, create `event_requirement` rows for required entries. Optionally distribute budget evenly or by priority weight.

**Request:** `overwrite`: when `false`, skip creating a requirement if one already exists for that `businessTypeId`; when `true`, replace existing requirements for mapped business types.

```json
{
  "overwrite": false
}
```

**Response:**

```json
{
  "eventId": 101,
  "createdRequirements": [
    {
      "id": 1001,
      "businessTypeId": 2,
      "title": "cake",
      "budgetAllocated": 300
    }
  ]
}
```

---

## 13. Search / Query APIs for Agent Use

### Search Businesses by Requirement

`POST /businesses/search`

**Request:**

```json
{
  "businessTypeId": 2,
  "location": "Jersey City",
  "maxBudget": 200,
  "filters": [
    { "key": "eggless_available", "value": "true" }
  ],
  "limit": 20
}
```

**Response:**

```json
{
  "results": [
    {
      "businessId": 501,
      "name": "Sweet Cakes",
      "location": "Jersey City",
      "rating": 4.7,
      "pricing": {
        "pricingModel": "fixed",
        "minPrice": 100,
        "maxPrice": 250
      },
      "metadata": [
        { "key": "eggless_available", "value": "true" }
      ]
    }
  ]
}
```

### Get Full Event Context

`GET /events/{eventId}/context`

**Purpose:** Returns event + event metadata + requirements + requirement metadata in one payload for agent planning.

**Response:**

```json
{
  "event": {
    "id": 101,
    "title": "Aarav Birthday",
    "location": "Jersey City",
    "budget": 3000,
    "guestCount": 25,
    "eventDate": "2026-05-10",
    "status": "planning"
  },
  "eventMetadata": [
    { "key": "theme", "value": "spiderman" }
  ],
  "requirements": [
    {
      "id": 1001,
      "title": "Birthday Cake",
      "businessTypeId": 2,
      "budgetAllocated": 150,
      "status": "open",
      "metadata": [
        { "key": "flavor", "value": "chocolate" }
      ]
    }
  ]
}
```

---

## 14. Recommended Status Enums

### event.status

| Value     | Description |
|----------|-------------|
| `draft`  | Initial state |
| `planning` | Active planning |
| `active` | Event in progress |
| `completed` | Event finished |
| `cancelled` | Event cancelled |

### event_requirement.status

| Value        | Description |
|-------------|-------------|
| `open`      | Open for matching |
| `matching`  | In matching process |
| `shortlisted` | Vendors shortlisted |
| `booked`    | Vendor booked |
| `closed`    | Requirement closed |

### match_result.status

| Value       | Description |
|------------|-------------|
| `suggested` | Initial suggestion |
| `viewed`   | User viewed |
| `shortlisted` | Shortlisted by user |
| `rejected` | Rejected by user |

### lead.status

| Value       | Description |
|------------|-------------|
| `sent`     | Lead sent |
| `viewed`   | Business viewed |
| `responded` | Business responded |
| `booked`   | Deal booked |
| `closed`   | Lead closed |

### user.user_type

| Value     | Description |
|----------|-------------|
| `customer` | Event planner |
| `business` | Business owner |
| `admin`   | Administrator |

### user.status

| Value     | Description |
|----------|-------------|
| `active` | Active user |
| `inactive` | Inactive user |

### business_member.role

| Value   | Description |
|--------|-------------|
| `owner` | Business owner |
| `staff` | Staff member |

---

## 15. Service Layer Expectations

Generate these services:

- `UserService`
- `EventTypeService`
- `BusinessTypeService`
- `EventService`
- `EventRequirementService`
- `BusinessService`
- `BusinessPricingService`
- `BusinessMemberService`
- `MatchService`
- `LeadService`
- `BusinessSearchService`

---

## 16. Domain Model / DTO Guidance (JdbcTemplate)

Generate separate:

- **Domain models** — Simple POJOs (no JPA annotations) for internal representation
- **DAOs** — Data Access Objects using `JdbcTemplate` / `NamedParameterJdbcTemplate` instead of JPA repositories
- **Request DTOs** — For incoming API payloads
- **Response DTOs** — For outgoing API payloads
- **Mappers** — Domain ↔ DTO conversion

Do **not** expose domain models directly from controllers. Use DTOs.

### Metadata Table Schema

All metadata tables use columns:

- `id`
- parent foreign key (e.g. `event_id`, `event_requirement_id`, `business_id`, `business_pricing_id`)
- `key`
- `value`
- `created_at`

---

## 17. Matching Logic for MVP

Implement a simple deterministic scoring algorithm.

### Score Components

Business type match is a **mandatory filter**: only consider businesses with matching `business_type_id`. The final score (0–1) is the sum of:

| Component | Weight |
|-----------|--------|
| Location match | +0.30 |
| Budget fit | +0.30 |
| Rating normalized | +0.20 |
| Metadata key-value overlap | +0.20 |

### Estimated Price Logic

- If `base_price` exists, use it
- Else if both `min_price` and `max_price` exist, use midpoint
- Else `null`

Return top N sorted by score descending.

---

## 18. Technical Requirements (JdbcTemplate)

Use:

- **Spring Boot 4.x** (for Spring AI 2.x agentic API compatibility)
- **Spring Web**
- **Spring JDBC** (includes `JdbcTemplate` and `NamedParameterJdbcTemplate`)
- **MySQL driver**
- **Flyway** migrations for schema
- **Lombok**
- **Bean Validation** annotations
- **Global exception handler**
- **Pagination** where useful
- **`@Transactional`** on service methods for create/update flows
- **DAO layer** using `JdbcTemplate` with named parameters for parameterized queries

### Pagination

For list endpoints (`GET /users`, `GET /users/{userId}/events`, `GET /businesses`, `GET /events/{eventId}/requirements`, etc.), support optional `page` and `size` query params. Response shape:

```json
{
  "content": [ /* items */ ],
  "totalElements": 100,
  "totalPages": 10,
  "size": 10,
  "number": 0
}
```

---

## 19. Cursor Prompt

Use this when scaffolding the API:

```
Generate a Spring Boot 4.x REST API for an event planning and business matching platform.

Use Aurora MySQL with JdbcTemplate (or NamedParameterJdbcTemplate) for data access and Flyway for schema migrations. Use Spring Boot 4.x for Spring AI 2.x agentic API compatibility.

Implement domain models (plain POJOs), DAOs (Data Access Objects using JdbcTemplate), services, controllers, DTOs, mappers, validation, and exception handling.

Use this domain model (tables):
- user
- event_type
- business_type
- event_type_business_type
- event
- event_metadata
- event_requirement
- event_requirement_metadata
- business
- business_metadata
- business_member
- business_pricing
- business_pricing_metadata
- match_result
- lead

Metadata tables use columns: id, parent foreign key, key, value, created_at

Build the REST endpoints exactly as described in the API spec.

Important behaviors:
- Creating/updating event also manages event_metadata rows
- Creating/updating event_requirement also manages event_requirement_metadata rows
- Creating/updating business also manages business_metadata rows
- Creating/updating business_pricing also manages business_pricing_metadata rows
- Generating matches should persist match_result rows using deterministic scoring
- Creating a lead from a match should derive event, requirement, business, and user automatically

Return DTOs, not domain models.
Add a global exception handler with consistent error format (error, code, details).
Use @Transactional for multi-table writes in service layer.
Add pagination (page, size) to list endpoints with Spring-style response (content, totalElements, totalPages).
Hash user passwords before storage.
```
