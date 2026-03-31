---
trigger: always_on
---

# Kotlin & Android Coding Standards

## General Preferences
- **Language:** Always use Kotlin.
- **UI Framework:** Use Jetpack Compose for all new UI components.
- **Architecture:** Follow MVVM pattern with Clean Architecture principles.
- **Dependency Injection:** Use Hilt (Dagger).

## Formatting
- Use 4 spaces for indentation (no tabs).
- Follow the official Kotlin Coding Conventions (PascalCase for classes, camelCase for variables).
- Always include trailing commas in Compose functions for better diffs.

## Resource Management
- Never hardcode strings; always add them to `res/values/strings.xml`.
- Use `rememberSaveable` for Compose state that needs to survive configuration changes.