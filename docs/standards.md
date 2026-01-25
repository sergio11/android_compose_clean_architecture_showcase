# Technical Standards - Simpsons Explorer App

## 1. Coding Style

### Kotlin Guidelines
- Follow [Official Kotlin Style Guide](https://kotlinlang.org/docs/coding-conventions.html).
- Use **Trailing Commas** where applicable.
- Max line length: 120 characters.

### Jetpack Compose
- Use `PascalCase` for `@Composable` functions that return `Unit`.
- Use `camelCase` for `@Composable` functions that return a value.
- Prefer `Modifier` as the first optional parameter of a Composable.
- All state should be hoisted where possible.

## 2. Static Analysis Tools

### detekt
- Strict ruleset for code smells and complexity.
- Custom threshold for cyclomatic complexity: 15.

### ktlint
- Standard rules for formatting.
- Auto-fix enabled on pre-commit hooks (recommended).

## 3. Modularization Conventions

### Module Types
- `:app`: Entry point, DI initialization.
- `:feature:[name]`: UI features (Characters, Episodes, Favorites).
- `:core:[name]`: Reusable UI components, design system, navigation.
- `:data`: Repository implementations, networking, database.
- `:domain`: UseCases, Domain Models, Repository Interfaces (Pure Kotlin).

### Dependency Rules
- `Domain` must not depend on any other module.
- `Data` depends on `Domain`.
- `Feature` depends on `Domain` and `Core`.

## 4. Git Strategy

### Trunk-Based Development (TBD)
- Branch from `main`.
- Feature branches should be short-lived (< 2 days).
- Merge via Pull Request with at least one approval and passing CI.

## 5. CI/CD Pipeline

- **Trigger**: Every push to any branch and PR.
- **Jobs**:
  1. `Lint`: Runs `detekt` and `ktlintCheck`.
  2. `Test`: Runs unit tests.
  3. `Build`: Ensures the app compiles.
  4. `Visual`: Runs Roborazzi (on PRs to main).
