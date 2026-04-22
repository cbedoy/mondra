# Project Constitution

## Architecture
- Clean Architecture mandatory
- Feature-based modularization

## Layers
- UI (Compose)
- Domain (UseCases)
- Data (Repositories)

## Rules
- UI MUST NOT access data layer
- Domain MUST be pure Kotlin
- No Android dependencies in domain

## State
- Use StateFlow
- Immutable state only

## Async
- Coroutines + Flow only

## UI
- Jetpack Compose only
- No business logic in Composables

## Naming
- UseCase: GetXUseCase
- ViewModel: XViewModel
- State: XState

## Limits
- Max 300 lines per file
