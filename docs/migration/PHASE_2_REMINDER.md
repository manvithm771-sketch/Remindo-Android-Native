# Phase 2 — Reminder feature migration map

Status: Started; inspection and migration boundaries established  
Branch: feature/room-local-storage  
Architecture baseline: ARCHITECTURE.md

## Scope

This phase is limited to Reminder feature ownership. Automation, To-do and Settings are out of scope.

## Existing implementation inspected

### Presentation
- features/reminders/presentation/ReminderHomeScreen.kt
- features/reminders/presentation/ReminderEditorScreen.kt
- features/reminders/presentation/ReminderDetailScreen.kt
- features/reminders/presentation/ReminderCalendarScreen.kt
- features/reminders/presentation/ReminderFeatureState.kt
- features/reminders/presentation/ReminderViewModel.kt
- features/reminders/presentation/ReminderViewModelFactory.kt

### Domain
- features/reminders/domain/model/ReminderItem.kt
- features/reminders/domain/policy/ReminderCompletionPolicy.kt
- features/reminders/domain/policy/ReminderOccurrencePolicy.kt
- features/reminders/domain/repository/ReminderRepository.kt
- features/reminders/domain/scheduling/ReminderAlarmController.kt

### Data
- features/reminders/data/repository/ReminderRepositoryImpl.kt
- features/reminders/data/mapper/ReminderJsonCodec.kt (legacy migration compatibility; do not remove during this phase)

### Navigation
- application/navigation/ReminderNavigation.kt
- application/navigation/RemindoNavHost.kt
- application/navigation/RemindoAppShell.kt
- core/navigation/RemindoDestination.kt

## Target ownership

```text
features/reminder/
├── presentation/
│   ├── dashboard/       # ReminderHomeScreen
│   ├── add/             # Add mode of shared editor
│   ├── details/         # ReminderDetailScreen
│   ├── calendar/        # ReminderCalendarScreen
│   ├── edit/            # Edit mode of shared editor; may share editor implementation
│   ├── components/      # Reminder-specific composables
│   ├── navigation/      # Reminder-owned navigation graph
│   └── viewmodel/       # ReminderViewModel and UI state/factory
├── domain/
│   ├── model/
│   ├── policy/
│   ├── repository/
│   └── scheduling/      # Domain scheduling contract/policy only
└── data/
    ├── local/           # Room DAO access adapters if feature-owned
    ├── mapper/
    └── repository/
```

The target paths are an ownership guide. We will not split a single shared Add/Edit editor into duplicate implementations merely to populate both folders.

## Existing behaviour that must remain intact

- Load and display reminders.
- Add and edit reminders, including validation of title, description and future date/time.
- Open reminder details and return using Back.
- Delete reminders and refresh the list.
- Enable and disable reminders.
- Hide one-time reminders from the home list when appropriate.
- Display recurring occurrences correctly in the calendar.
- Mark occurrences completed.
- Schedule, cancel and reconcile alarms after persistence changes.
- Preserve Room entity mapping, identifiers, table schema and existing user data.
- Preserve the legacy JSON importer and codecs required for upgrades.

## Navigation constraints

The current app has a central NavHost and reminder route registrations in application/navigation/ReminderNavigation.kt. Moving to a feature-owned graph must preserve existing route behaviour, onboarding entry points, deep links/arguments, and ViewModel scoping.

The user's requirement is a Reminder-owned navigation stack with Back returning to the prior Reminder page. Dashboard stack retention across tab switches must be implemented only after confirming the app's current root navigation behaviour and the desired tab restoration semantics.

## Migration sequence

1. Complete call-site/reference inventory for all Reminder classes, routes, factories, DI providers, Room mappings and tests.
2. Confirm Reminder business rules and page-to-page interactions with the product owner.
3. Move packages in small dependency-safe groups and update imports/DI/navigation registrations.
4. Keep Room schema and alarm side-effects unchanged.
5. Build and run Reminder-related unit/instrumentation tests.
6. Review the diff and validate the reminder flows on a device before closing Phase 2.

## Current status and safety

This document records inspection and the proposed migration map. No Reminder source files have been moved or rewritten as part of this mapping step. Do not delete or replace existing implementations until the migration compiles and behaviour is verified.
