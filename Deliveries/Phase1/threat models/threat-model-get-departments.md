# Threat Model Description: GET /api/departments

## What this flow does
This flow allows an authenticated user to list departments through `GET /api/departments`.

## Main components
- API Client
- Security Filter (`JWT`)
- Department Controller
- Department DB
- Audit Log Store
- Public API trust boundary

## Main security concerns (simple view)
- Unauthorized access to department data
- Token spoofing or invalid identity context
- Data exposure beyond allowed scope
- Enumeration or scraping of organization structure
- Missing traceability for sensitive reads

## Existing controls in the design
- `HTTPS` for external list requests
- JWT validation before controller execution
- Role and request checks before data access
- Read access through controlled service/controller path
- Access outcomes written to audit logs

## Expected secure outcome
Only permitted users can view department data, with access events logged for accountability.

