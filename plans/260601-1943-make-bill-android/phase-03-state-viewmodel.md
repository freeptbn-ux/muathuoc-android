# Phase 03: State Management & Database Persistence
Status: ✅ Completed
Dependencies: Phase 02

## 1. Objective
Design and implement the persistence and state management layers of the application. Establish a Room Database for storing the active drug billing list, a Repository pattern for data access, and a Jetpack Compose-compatible ViewModel managing state via Kotlin `StateFlow`. Crucially, implement the **Reactive Re-indexing** engine to auto-recompute list order (STT 1 to N) dynamically upon modifications.

## 2. Requirements & Architecture
### A. Database Persistence (Room SQLite)
1. **Entity Definition (`DrugEntity.kt`):**
   - Fields: `stt` (Int), `name` (String), `brand` (String), `quyCach` (String), `quantity` (Int), and a primary key `id` (Auto-increment Long) to identify records independently of their display sequence.
2. **Data Access Object (`DrugDao.kt`):**
   - Methods for: inserting, updating, deleting rows, retrieving items sorted by `stt`, and clearing the table.
3. **App Database (`AppDatabase.kt`):**
   - Singleton Room database initializer.

### B. Business Logic & ViewModel (`DrugViewModel.kt`)
1. **UI State Representation:**
   - Expose a readonly `StateFlow<List<DrugItem>>` representing the current live reactive table.
2. **Reactive Re-indexing Engine:**
   - Implementing this logic is key. When items are added, deleted, or imported:
     - **Addition:** Append a new item at index `N+1`.
     - **Deletion:** Filter out the item, and re-map the remaining items such that the first has `STT = 1`, the second `STT = 2`, ..., up to `N`. Update these sequence values in Room immediately.
     - **Import:** Replace the database records, setting sequential `STT` values from `1` to `M` for imported drugs.
3. **State Operations:**
   - `addDrug(name: String, brand: String, quyCach: String, quantity: Int)`
   - `incrementQuantity(itemId: Long)` / `decrementQuantity(itemId: Long)`
   - `updateQuantity(itemId: Long, newQty: Int)`
   - `deleteDrug(itemId: Long)`
   - `clearList()`
   - `importFromList(items: List<DrugItem>)`

## 3. Implementation Steps
1. [x] Create Room Entity, DAO, and AppDatabase.
2. [x] Write `DrugRepository.kt` coordinating Room storage and thread dispatching (using `Dispatchers.IO`).
3. [x] Implement `DrugViewModel.kt` containing state holders, coroutines for DB transactions, and the dynamic re-indexing mapper.
4. [x] Write JVM unit tests in `app/src/test/java/com/makebill/android/DrugViewModelTest.kt` using standard Compose Coroutine Dispatchers.

## 4. Files to Create/Modify
- `app/src/main/java/com/makebill/android/data/local/DrugEntity.kt` - Room table structure.
- `app/src/main/java/com/makebill/android/data/local/DrugDao.kt` - Room query interfaces.
- `app/src/main/java/com/makebill/android/data/local/AppDatabase.kt` - SQLite database holder.
- `app/src/main/java/com/makebill/android/data/repository/DrugRepository.kt` - Repository abstraction.
- `app/src/main/java/com/makebill/android/ui/viewmodel/DrugViewModel.kt` - ViewModel containing reactive re-indexing calculations.
- `app/src/test/java/com/makebill/android/DrugViewModelTest.kt` - Unit tests for Room & ViewModels.

## 5. Test & Verification Criteria
JUnit testing will automatically verify state management:
- [x] Test Room DAO queries in memory using standard Android testing libraries.
- [x] Test `DrugViewModel` state flow:
  - Add multiple drugs and verify that `STT` numbers increment consecutively.
  - Delete an item from the middle of the list (e.g., STT 3 in a list of 5) and verify that the remaining items are instantly re-indexed (STT values become 1, 2, 3, 4 sequentially).
  - Increment/decrement quantities and ensure quantities adjust correctly without disrupting the sequence.
  - Import a custom list, verify validation, and check that standard auto-reindexing is applied.

👉 **Verification Command:** `./gradlew test --tests "com.makebill.android.DrugViewModelTest"`

---
Next Phase: [Phase 04: Material 3 Jetpack Compose UI](./phase-04-compose-ui.md)
