# Threat Model Description: POST /api/departments

## What this flow does
This flow allows authenticated `ADMIN` or `MANAGER` users to create departments using `POST /api/departments`.

## Main components
- API Client
- Security Filter (`JWT`)
- Department Controller
- Department DB
- Audit Log Store
- Public API trust boundary

## Main security concerns (simple view)
- Unauthorized department creation
- Forged or invalid JWT identity
- Input tampering (invalid or malicious department data)
- Duplicate records or integrity issues
- Missing records of create actions

## Existing controls in the design
- `HTTPS` for external create requests
- JWT validation before controller execution
- Role checks at controller/service level
- Validation and constrained persistence for department records
- Creation outcomes written to audit logs

## Expected secure outcome
Only authorized roles can create valid departments, and every create operation is auditable.

