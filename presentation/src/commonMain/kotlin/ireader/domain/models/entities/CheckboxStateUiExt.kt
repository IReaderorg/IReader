package ireader.domain.models.entities

import androidx.compose.ui.state.ToggleableState

/**
 * Convert [CheckboxState] to Compose [ToggleableState] for UI rendering.
 * Kept in `:presentation` so `:domain` stays free of Compose UI types.
 */
fun <T> CheckboxState<T>.asToggleableState(): ToggleableState = when (this) {
    is CheckboxState.State.Checked -> ToggleableState.On
    is CheckboxState.State.None -> ToggleableState.Off
    is CheckboxState.TriState.Include -> ToggleableState.On
    is CheckboxState.TriState.Exclude -> ToggleableState.Off
    is CheckboxState.TriState.None -> ToggleableState.Indeterminate
}
