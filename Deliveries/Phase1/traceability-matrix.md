# Phase 1 - Traceability Matrix

## 1. Matrix Objective
This matrix links each requirement to:
- Threat(s)
- Planned control(s)
- Planned test(s)
- OWASP ASVS reference(s)

This is a design-stage traceability baseline for Phase 2 execution.

Threat IDs use endpoint-scoped notation from the threat-model files:
- `T-1-*` Login
- `T-2-*` Registration
- `T-3-*` Document deletion
- `T-5-*` Department creation
- `T-6-*` Document upload
- `T-7-*` Department read endpoints

## 2. Planned Future Controls
| Planned Control ID | Description |
|---|---|
| PC-001 | Anti-automation controls for public authentication endpoints |
| PC-002 | Token revocation/session invalidation model |
| PC-003 | Malicious upload/content security controls |
| PC-004 | Secure privileged-bootstrap policy |
| PC-005 | Secret lifecycle policy (strength + rotation + non-default enforcement) |
| PC-006 | Audit coverage gate in code review/tests/CI |

## 3. Requirement -> Threat -> Control -> Test -> ASVS

| Trace ID | Requirement ID | Threat ID(s) | Control ID(s) | Test ID(s) | ASVS Ref(s) | Coverage State |
|---|---|---|---|---|---|---|
| TM-001 | FR-001 | T-2-001, T-2-003, T-2-004, T-2-010 | C-001, C-004, C-005, C-012 | ST-001, ST-002, ST-114 | V2.2.1, V6.3.8 | Planned |
| TM-002 | FR-002 | T-1-001, T-1-002, T-1-003, T-1-008, T-3-002 | C-001, C-002, C-003, C-013, PC-001, PC-002 | ST-003, ST-101, ST-110, ST-115, ST-117 | V6.3.1, V9.1.1, V9.2.1 | Planned |
| TM-003 | FR-003 | T-7-003, T-7-006, T-7-010 | C-006 | ST-103 | V8.2.2, V8.3.1 | Planned |
| TM-004 | FR-004 | T-3-003, T-3-010 | C-006 | ST-104 | V8.2.2, V8.2.3 | Planned |
| TM-005 | FR-005 | T-7-006, T-7-007, T-7-010 | C-001, C-006 | ST-102 | V8.2.1, V8.4.2 | Planned |
| TM-006 | FR-006 | T-5-007, T-5-008, T-5-009, T-5-010, T-5-011, T-7-010, T-7-011 | C-007, C-012, C-014 | ST-004, ST-005, ST-006, ST-126 | V8.2.1, V8.2.2, V2.3.2 | Planned |
| TM-007 | FR-007 | T-6-004, T-6-005, T-6-007, T-6-008, T-6-009, T-6-012 | C-008, C-010, C-011, C-012, PC-003 | ST-007, ST-105, ST-106, ST-108, ST-109, ST-116 | V5.1.1, V5.2.1, V5.2.2, V5.3.2 | Planned |
| TM-008 | FR-008 | T-7-004, T-7-006, T-7-007, T-7-008, T-7-009, T-7-010 | C-009 | ST-121 | V8.2.2, V8.3.1 | Planned |
| TM-009 | FR-009 | T-3-001, T-3-003, T-3-007, T-3-008, T-3-010, T-3-011 | C-009, C-010, C-011 | ST-107, ST-108, ST-111 | V8.2.1, V8.2.2, V5.3.2 | Planned |
| TM-010 | FR-010 | T-1-004, T-1-005, T-3-005, T-5-005, T-6-006, T-7-005 | C-014, PC-006 | ST-113 | V16.2.1, V16.3.3 | Planned |
| TM-011 | FR-011 | T-2-010, T-5-002, T-1-010 | C-021, PC-004, PC-005 | ST-118 | V6.3.2, V6.4.1 | Planned |
| TM-012 | NFR-001 | T-3-001, T-3-002, T-5-001, T-7-001 | C-001, C-002, PC-002 | ST-101, ST-110, ST-117 | V7.2.2, V9.1.1 | Planned |
| TM-013 | NFR-002 | T-6-009, T-6-010 | C-011 | ST-109 | V5.1.1, V5.2.1 | Planned |
| TM-014 | NFR-003 | T-5-004, T-5-009, T-3-009 | C-015, C-016 | ST-123 | V2.3.3 | Planned |
| TM-015 | NFR-004 | T-1-002, T-5-002, T-6-004, T-6-005 | C-017 | ST-120 | V15.1.1, V15.1.2 | Planned |
| TM-016 | NFR-005 | T-6-011, T-3-008 | C-018 | ST-119 | V13.2.2, V15.2.3 | Planned |
| TM-017 | NFR-006 | T-1-006, T-1-007, T-2-007, T-3-006, T-3-007, T-5-006, T-5-007, T-6-008, T-7-006, T-7-007 | C-019 | ST-122 | V14.2.6, V15.3.1 | Planned |
| TM-018 | SR-001 | T-1-001, T-1-009, T-2-009 | C-004 | ST-124 | V11.4.2 | Planned |
| TM-019 | SR-002 | T-1-002, T-5-002, T-7-002, T-6-001 | C-003, PC-005 | ST-125 | V11.1.1, V13.3.1 | Planned |
| TM-020 | SR-003 | T-3-001, T-3-002, T-5-001, T-7-001, T-6-001 | C-003, PC-002 | ST-110, ST-117 | V9.2.1, V7.4.1 | Planned |
| TM-021 | SR-004 | T-1-003, T-2-002, T-2-008, T-1-008 | C-001, C-002 | ST-101 | V8.2.1, V8.3.1 | Planned |
| TM-022 | SR-005 | T-3-003, T-3-010, T-3-011, T-5-010, T-5-011, T-6-007, T-6-012, T-7-003, T-7-004, T-7-010, T-7-011 | C-006, C-007, C-008, C-009 | ST-102, ST-103, ST-104, ST-105, ST-106, ST-107, ST-121 | V8.2.1, V8.2.2, V8.3.1 | Planned |
| TM-023 | SR-006 | T-6-005, T-6-011 | C-010 | ST-108 | V5.3.2, V5.3.3 | Planned |
| TM-024 | SR-007 | T-6-004, T-6-005, T-6-010, T-6-011 | C-011, PC-003 | ST-111, ST-116 | V5.4.1, V5.4.2 | Planned |
| TM-025 | SR-008 | T-2-003, T-3-004, T-5-003, T-7-003, T-6-003 | C-012 | ST-001, ST-112 | V2.2.1, V2.2.2 | Planned |
| TM-026 | SR-009 | T-1-006, T-1-007, T-2-006, T-3-006, T-3-007, T-5-006, T-5-007, T-6-008, T-7-007 | C-013 | ST-112 | V16.5.1, V16.5.4 | Planned |
| TM-027 | SR-010 | T-1-005, T-2-005, T-3-005, T-5-005, T-6-006, T-7-005 | C-014, PC-006 | ST-113 | V16.2.1, V16.3.3, V16.4.2 | Planned |
| TM-028 | SR-011 | T-2-004, T-2-010, T-1-010 | C-005 | ST-114 | V8.2.3, V15.3.3 | Planned |
| TM-029 | SR-012 | T-3-003, T-6-007, T-7-003, T-7-007 | C-015 | ST-121 | V8.2.2, V8.3.3 | Planned |
| TM-030 | SR-013 | T-2-001, T-2-006, T-5-004, T-5-009 | C-015 | ST-002, ST-126 | V2.3.2, V2.3.3 | Planned |
| TM-031 | SR-014 | T-2-003, T-3-004, T-5-003, T-7-003 | C-020 | ST-127 | V5.3.4 | Planned |

