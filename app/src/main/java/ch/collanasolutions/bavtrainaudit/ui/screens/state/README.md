# Wagon / Train UI State Models

This folder contains **UI state models** used by the wagon & train screens.  
They are presentation objects and should normally live in the ViewModel layer, not as database entities.

Each state class should provide:

- `toDatabase()`: converts the UI state to the corresponding DTO/entity.
- `fromDatabase(...)`: builds the UI state from DTOs/entities.

Nesting / relationships:

- `TrainInfoState`
  - `List<WagonDataState>`
    - `List<WagonErrorEntryState>`
      - `WagonErrorCodeState`

So:
- A train has many wagons.
- A wagon has many error entries.
- Each error entry references a single error code.
