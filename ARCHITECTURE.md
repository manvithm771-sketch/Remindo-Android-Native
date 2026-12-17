# Remindo Architecture

Status: Phase 1 foundation — approved architecture v1  
Scope: Kotlin + Jetpack Compose Android application  
Package root: `com.pixel.callreminderprototype`

## 1. Architectural objective

Organise Remindo around four independently owned dashboard features while preserving the existing application behaviour, Room data, alarm scheduling, notifications, onboarding and Android integrations.

This document defines the target boundaries and migration rules. It does not claim that the target folder structure or four independent navigation stacks have already been implemented.

## 2. Top-level ownership

```text
com.pixel.callreminderprototype/
├── app/             # Android entry point and application composition
├── features/
│   ├── reminder/    # Reminder dashboard and its pages
│   ├── automation/  # Weather, Tablets, Auto and Hydration
│   ├── todo/        # To-do dashboard and its pages
│   ├── settings/    # Settings dashboard, profile card and settings pages
│   └── onboarding/  # Account creation and first-run permission flow
├── core/            # Shared UI, navigation contracts, database and common APIs
├── platform/        # Android system integrations
└── di/              # Dependency wiring (or existing application/di during transition)
```

Each of the four dashboard features follows the same internal dependency model:

```text
feature/
├── presentation/    # Compose screens, UI state, ViewModels and feature navigation
├── domain/          # Feature models, repository contracts and use cases
└── data/            # Repository implementations, Room/API sources and mappers
```

Presentation depends on domain abstractions. Data implements domain repository contracts. Domain must not depend on Android UI, Room, Retrofit or platform implementations.

## 3. Dashboard page ownership

### Reminder
- Dashboard
- Add Reminder
- Reminder Details
- Remindo Calendar
- Edit Reminder

### Automation
- Dashboard
- Weather
- Add Weather Report
- Tablets Reminder
- Add Tablets Reminder
- Auto Reminder
- Add Auto Reminder
- Hydration Reminder
- Add Hydration Reminder

Weather is part of Automation in the target architecture. Its existing API, location, repository and scheduling behaviour must be preserved during relocation.

### To-do
- Dashboard
- Add Task
- To-do Calendar
- Progress
- Task Details

### Settings
- Dashboard
- Profile Card
- FAQ
- Permissions
- Feature Request and Issues
- Privacy Policy

The Settings profile card is Settings-owned UI. Existing profile/account persistence and onboarding remain available to the flows that currently depend on them; moving the card does not authorise deleting profile infrastructure.

## 4. Shared core and platform ownership

- `core/navigation`: app-level dashboard destination contracts and navigation coordination.
- `core/ui` or existing `core/designsystem`: theme, typography and shared Compose design components.
- `core/components`: shared bottom navigation and reusable app-wide components.
- `core/database`: Room database provider, database configuration and shared converters.
- `core/common`: genuinely cross-feature utilities and result abstractions.
- `platform`: Android-specific alarm, notification, permission, telecom, TTS, location and lifecycle adapters.
- `app` / existing application composition: MainActivity, Application class, app shell and dependency composition.

Bottom navigation is visible only on the four dashboard root screens. Its visual interaction and sound effect are shared infrastructure. Secondary pages hide it.

## 5. Navigation requirements

- Each dashboard owns a navigation graph for its secondary pages.
- Back from a secondary page returns to the previous page in that dashboard.
- The four dashboard roots are the primary destinations.
- Switching dashboards should preserve each dashboard's own back stack unless a later product decision changes this requirement.
- Navigation implementation must be checked against the currently working route behaviour before replacement.
- Onboarding routes remain supported and are not folded into a dashboard graph.

## 6. Data ownership and Room

Each dashboard owns its feature data and repository contracts. The current single Room database remains the persistence foundation; independent feature ownership does not require four separate database files.

During migration:
- Preserve the existing database name, entity/table names, primary keys, converters and schema compatibility.
- Preserve DAO query semantics and repository behaviour.
- Do not introduce destructive migrations.
- Keep the one-time legacy importer and its compatibility readers until upgrade safety is verified.
- Move Room entities/DAOs or reorganise packages only with corresponding schema and migration review.

## 7. Migration constraints

1. Work only on the approved feature branch; do not modify `main`.
2. Migrate incrementally; no wholesale rewrite.
3. Inspect references and dependency direction before moving a file.
4. Preserve UI appearance and existing user-visible flows.
5. Preserve reminder and automation scheduling, alarm reconciliation, notifications, TTS, telecom, weather API and onboarding.
6. Update package declarations, imports, DI bindings and tests together.
7. Build and run relevant tests after each migration unit.
8. Do not delete old implementations until replacements compile, tests pass and behaviour is verified.
9. Keep user data and Room upgrade compatibility intact.
10. Review the diff and report validation before proceeding to the next phase.

## 8. Phase sequence

- Phase 1: establish and document architecture boundaries and conventions.
- Phase 2: migrate Reminder ownership.
- Phase 3: consolidate Weather and Automation under Automation.
- Phase 4: migrate To-do ownership.
- Phase 5: establish Settings UI and ownership while preserving profile/onboarding infrastructure.
- Phase 6: complete shared navigation/core alignment, regression tests and device validation.

## 9. Current implementation versus target

The current repository already contains feature-oriented packages and central application navigation. Some screen implementations are shared (for example, Add/Edit Reminder may use one editor screen), Weather currently has a separate feature package, and profile/onboarding code is separate. These are migration inputs, not reasons to duplicate or discard working implementations.

The target structure is an ownership model. Screen files may remain shared within a feature when that accurately represents their implementation. The migration must not create empty duplicate screens merely to match a folder diagram.
