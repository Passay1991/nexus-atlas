# Security and Data Handling

## Non-negotiable rules

- Never commit lead exports, personal data, access tokens, passwords, API keys, private keys, payment data or customer records.
- Keep the public repository limited to source code, documentation, tests and synthetic examples.
- Store secrets outside source control using a dedicated secret manager or Android Keystore-backed mechanisms where appropriate.
- Do not treat a publicly visible phone number or email address as marketing consent.
- Record source, purpose, legal basis/permission, jurisdiction and opt-out status for contact records where applicable.
- Apply least privilege to agents and integrations. An agent that proposes a change must not automatically receive unrestricted production credentials.
- Require explicit approval for financial movement, spending, bulk messaging, account creation, public publishing and production deployment.

## Lead data

Real lead data must be handled in a private, access-controlled environment. Imports should be validated, deduplicated and processed in batches. Sensitive fields should be minimized, encrypted at rest where feasible, and excluded from logs and analytics. Retention and deletion must follow applicable law and documented business purpose.

## Development and release

1. Use synthetic fixtures in tests.
2. Scan commits for secrets and sensitive exports.
3. Review dependency and permission changes.
4. Run unit, integration and security checks in a sandbox.
5. Require an authorized release approval.
6. Preserve an audit trail and a rollback plan.

## Incident response

If a secret or personal-data export is committed, treat it as exposed: revoke or rotate credentials, restrict repository access as needed, remove the data from repository history using an approved process, and assess notification obligations. Deleting a file in a later commit alone is not sufficient.
