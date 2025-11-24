package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Type-safe description of a single form field.
 *
 * This is a UI-agnostic model that [CustomField] and [SelectFieldRenderer] use
 * to decide:
 * - What control to render (text field, number, switch, select, …).
 * - Which value to show.
 * - Whether to show errors, disable input or limit width.
 *
 * Flags:
 * - [required]: the field must be filled (validation layer decides what that means).
 * - [showError]: when true, the UI is allowed to show [error].
 * - [enabled]: when false, the field should be rendered read-only / greyed out.
 * - [maxWidth]: layout hint used by the UI (e.g. inside a FlowRow) to keep fields compact.
 */
sealed class FormField<T>(
    open val key: String,
    open val label: String,
    open val value: T,
    open val error: String? = null,
    open val required: Boolean = false,
    open val showError: Boolean = false,
    open val enabled: Boolean = true,
    open val maxWidth: Dp = 150.dp,
) {

    /**
     * Plain text field.
     *
     * Typical uses: names, codes, short descriptions, etc.
     * [value] is never null; an empty string represents "no input".
     */
    data class Text(
        override val key: String,
        override val label: String,
        override val value: String,
        override val error: String? = null,
        override val required: Boolean = false,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
        val singleLine: Boolean = true,
    ) : FormField<String>(key, label, value, error, required, showError, enabled, maxWidth)

    /**
     * Integer number field.
     *
     * Typical uses: counts, ages, units…
     * [value] is nullable; `null` usually means "no value set yet".
     */
    data class IntNumber(
        override val key: String,
        override val label: String,
        override val value: Int?,
        override val error: String? = null,
        override val required: Boolean = false,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
    ) : FormField<Int?>(key, label, value, error, required, showError, enabled, maxWidth)

    /**
     * Floating-point number field.
     *
     * Typical uses: amounts, measurements, percentages…
     * [value] is nullable; `null` means "empty" or "invalid" depending on the UI logic.
     */
    data class FloatNumber(
        override val key: String,
        override val label: String,
        override val value: Float?,
        override val error: String? = null,
        override val required: Boolean = false,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
    ) : FormField<Float?>(key, label, value, error, required, showError, enabled, maxWidth)

    /**
     * Boolean toggle field.
     *
     * Typical uses: flags like "Is active", "Receive newsletter", etc.
     * [value] is always non-null.
     */
    data class BooleanField(
        override val key: String,
        override val label: String,
        override val value: Boolean,
        override val error: String? = null,
        override val required: Boolean = false,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
    ) : FormField<Boolean>(key, label, value, error, required, showError, enabled, maxWidth)

    /**
     * Generic select / dropdown field.
     *
     * Typical uses: country, status, type…
     *
     * @param TOption Type of the items in [options] and [value].
     * @property optionLabel Maps each option to the text shown in the UI.
     * @property options     Available options. Can be null or empty if data is not loaded.
     *
     * [value] is nullable; `null` means "no selection".
     */
    data class Select<TOption>(
        override val key: String,
        override val label: String,
        override val value: TOption?,
        override val error: String? = null,
        override val required: Boolean = false,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
        val optionLabel: (TOption) -> String,
        val options: List<TOption>?,
    ) : FormField<TOption?>(key, label, value, error, required, showError, enabled, maxWidth)
}