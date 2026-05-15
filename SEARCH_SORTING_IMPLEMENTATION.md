# Searchable Select - Prioritized Sorting Implementation

## Summary
Implemented prioritized search sorting for the `SearchableSelect` form field component to improve user experience when searching for error codes and other searchable data.

## Changes Made

### File Modified
- `app/src/main/java/ch/collanasolutions/bavtrainaudit/ui/common/form/SelectFieldRenderer.kt` (lines 232-263)

### Implementation Details

The filtering logic now sorts search results by relevance using a three-tier priority system:

1. **Priority 0 - Exact Matches** (Highest priority)
   - Results that exactly match the search query (case-insensitive)
   - Example: Searching "3.4.2" shows exact "3.4.2 - Department - Group..." entries first

2. **Priority 1 - Starts-With Matches** (Medium priority)
   - Results that start with the search query (case-insensitive)
   - Example: Searching "3.4" shows all "3.4.x - ..." entries

3. **Priority 2 - Substring Matches** (Lowest priority)
   - Results that contain the search query anywhere in the label
   - Example: Searching "3.4" also shows entries with "3.4" in department or deficit fields

### Secondary Sorting
Within each priority level, results are sorted **alphabetically** (case-insensitive) to ensure consistent ordering.

### Performance
- Maintains the existing 50-result limit to prevent memory issues with large datasets
- Efficient sorting using Kotlin's `sortedWith` comparator
- No impact on filter performance

## Usage Example

When using the `WagonErrorForm` (line 162 in WagonErrorForm.kt):

```kotlin
CustomField(
    field = FormField.SearchableSelect(
        key = "errorCode",
        label = stringResource(R.string.wagon_error_error_code_label),
        value = selectedErrorCode,
        options = errorCodeOptions,
        optionLabel = { it.completeName },
        // ...
    ),
    // ...
)
```

**User Experience:**
- Typing "3.4.2" → Exact "3.4.2" codes appear first
- Typing "3.4" → All "3.4.x" codes grouped at top, then codes containing "3.4" elsewhere
- Typing "Brake" → All entries with "Brake" in any field, sorted by where match occurs

## Benefits

✅ **Better User Experience**: Most relevant results appear first
✅ **Faster Selection**: Users find exact matches immediately
✅ **Consistent Behavior**: Alphabetical secondary sorting ensures predictable results
✅ **No Breaking Changes**: Existing functionality preserved, only ordering improved

## Testing Recommendations

1. Test with error code search (WagonErrorForm)
2. Test with station search (TrainInfoScreen - border stations, control stations)
3. Verify numeric searches (e.g., "3.4", "3.4.2")
4. Verify text searches (department names, deficit descriptions)
5. Verify edge cases (empty search, single character, special characters)

## Date Implemented
May 15, 2026

