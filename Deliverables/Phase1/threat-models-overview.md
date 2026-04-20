# Phase 1 - Threat Models Overview

## 1. Objective
This document provides only the consolidated overview of Phase 1 threat modeling.
Detailed threats, attack scenarios, and per-flow prioritization remain in the individual files under `Deliverables/Phase1/threat-models/`.

## 2. Modeled Threat-Model Set

| Flow | Threat Model File | Threat ID Prefix | Threat Count |
|---|---|---|---:|
| [Authentication Login](./threat-models/threat-model-auth-login.md) | `threat-model-auth-login.md` | T-1-* | 10 |
| [Authentication Registration](./threat-models/threat-model-auth-register.md) | `threat-model-auth-register.md` | T-2-* | 10 |
| [Document Deletion](./threat-models/threat-model-delete-document.md) | `threat-model-delete-document.md` | T-3-* | 11 |
| [Department Creation](./threat-models/threat-model-post-department.md) | `threat-model-post-department.md` | T-5-* | 11 |
| [Document Upload](./threat-models/threat-model-uploadDocument.md) | `threat-model-uploadDocument.md` | T-6-* | 12 |
| [Department GET Endpoints](./threat-models/threat-model-get-department.md) | `threat-model-get-department.md` | T-7-* | 11 |

Total modeled threats: **65**

STRIDE distribution across the full set:

| STRIDE Category | Count |
|---|---:|
| Spoofing | 12 |
| Tampering | 13 |
| Repudiation | 6 |
| Information Disclosure | 12 |
| Denial of Service | 12 |
| Elevation of Privilege | 10 |

## 3. Method Used

### 3.1 STRIDE Identification Process
For each endpoint flow:
- A DFD decomposition was created (actor, processes, data stores, trust boundaries).
- Threats were identified with STRIDE and documented as one row per threat.
- Each row includes: unique threat ID, affected component, and concrete attack scenario.

Threat IDs are scoped by flow (`T-<flow>-<sequence>`), which keeps references explicit and avoids cross-flow ambiguity.

### 3.2 DREAD Risk Ranking Process
After STRIDE identification, each threat row was scored with DREAD:
- Damage
- Reproducibility
- Exploitability
- Affected Users
- Discoverability

Scores are assigned on a **1 to 10** scale per criterion and then combined into a single DREAD score.

## 4. DREAD Calculation

Formula used in all threat-model files:

$$
DREAD = \frac{Damage + Reproducibility + Exploitability + AffectedUsers + Discoverability}{5}
$$

Worked example (from `T-3-003`):

$$
\frac{10 + 9 + 8 + 9 + 9}{5} = 9.0
$$

Risk prioritization (`High` / `Medium` / `Low`) is then assigned per model using:
- The DREAD ranking order (highest to lowest), and
- Security impact context of the specific endpoint flow.

## 5. Source of DREAD Values
The values for Damage, Reproducibility, Exploitability, Affected Users, and Discoverability were collected during model authoring from these inputs:
- The DFD and trust boundaries of each flow.
- The exact STRIDE attack scenario written for each threat row.
- Exposure level of the endpoint (public vs authenticated).
- Nature of impacted assets (credentials, department data, document data, audit evidence).
- Expected attacker capability and required preconditions.
- Expected blast radius and likelihood of repeatability.

In short: DREAD values were assigned by analyst judgment grounded in each threat model's concrete DFD context and attack scenario, not by generic defaults.

## 6. Assumptions and Limitations
- This is a pre-implementation assessment.
- DREAD values are planning-stage estimates and must be revalidated with implementation evidence in Phase 2.
- Runtime results (integration tests, DAST/IAST, pentest findings) can change final risk posture.
