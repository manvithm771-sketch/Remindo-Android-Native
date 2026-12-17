# UI architecture

The UI is organized around the four main Remindo dashboards:

- `dashboard/reminder`: one-time reminders and their subpages.
- `dashboard/automation`: recurring automation, including Auto Reminder, Tablets, Hydration, and Weather subpages.
- `dashboard/todo`: task list and its editor, calendar, and progress subpages.
- `dashboard/settings`: settings and profile pages.

Onboarding remains under `onboarding/` because it is an entry flow, not one of the four main dashboards.

Each dashboard keeps its own screens, components, state, and ViewModels where those files exist. Shared design-system components and theme remain in the existing common/core layers; this change does not duplicate them.

This is a source-folder organization change. Existing Kotlin package declarations and screen behavior are intentionally preserved to avoid an unrelated package/API migration.
