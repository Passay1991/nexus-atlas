# Nexus Atlas — Architecture

## Product boundary

Nexus Atlas is an Android-first commercial intelligence and operations platform. This repository is the source of truth for application code and technical decisions. The current implementation is an early scaffold, not a deployed or autonomous system.

## Initial architecture

- **Android client:** Kotlin, Jetpack Compose, lifecycle-aware state and navigation.
- **Local persistence:** Room/SQLite for structured operational data and offline-first workflows.
- **Background work:** WorkManager for deferrable, retryable jobs; execution is subject to Android scheduling and device constraints.
- **Domain layer:** use cases and policies independent of UI and external providers.
- **Integration layer:** provider adapters for AI models, CRM, messaging, payments and analytics. No provider is enabled by default.
- **Governance:** approval queue, role/permission checks, audit events and explicit action states.
- **Research and knowledge:** source-attributed records, evidence confidence, timestamps, version history and experiment results.

## Planned modules

1. Admin authentication and session management.
2. Single administrative chat and command orchestration.
3. Alerts, approvals and audit history.
4. CRM import, deduplication, segmentation and consent tracking.
5. Agent registry and permission boundaries.
6. Persistent knowledge library and research workflows.
7. Growth intelligence and 24-hour reporting.
8. Global market and business opportunity research.
9. Content, SEO, social and launch planning.
10. WhatsApp and email relationship workflows.
11. Digital products, commerce and marketplace adapters.
12. Finance dashboard and transaction approval workflow.
13. Sandbox, test evidence, controlled promotion and rollback.

## Data separation

- **Operational data:** leads, campaigns, tasks and events.
- **Knowledge data:** sources, claims, evidence, topics and relationships.
- **Strategic data:** hypotheses, decisions, experiments and measured outcomes.
- **Secrets:** stored only in a dedicated secret manager or platform secure storage; never committed to Git.

## Execution policy

- Start with a zero-spend configuration.
- External writes, publishing, bulk messaging, purchases, transfers and production changes require explicit policy authorization and, where configured, human approval.
- Run code and integration changes in a sandbox before production.
- Record actor, action, target, timestamp, approval and outcome.
- Provide idempotency, retry limits and rollback paths for supported operations.

## Milestones

See the README for implementation phases. Each milestone must include tests and a status report distinguishing implemented, simulated and unavailable features.
