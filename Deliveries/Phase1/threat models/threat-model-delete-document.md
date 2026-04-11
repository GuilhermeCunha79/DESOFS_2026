# Threat Model Description: DELETE /api/documents/{id}

## What this flow does
This flow allows an authenticated caller to request deletion of a document using `DELETE /api/documents/{id}`.

## Main components
- API Client
- Security Filter (`JWT`)
- Document Controller
- Document DB
- Audit Log Store
- Public API trust boundary

## Main security concerns (simple view)
- Unauthorized deletion attempts
- Token misuse or forged authentication context
- Deleting the wrong document ID
- Abuse of delete operations to cause data loss
- Missing evidence of who deleted what

## Existing controls in the design
- `HTTPS` for external delete requests
- JWT validation before controller execution
- Authenticated principal context passed to business logic
- Controlled delete operation through service/controller path
- Delete outcomes written to audit logs

## Expected secure outcome
Only authorized users can delete permitted documents, and deletion actions are traceable for investigation.

