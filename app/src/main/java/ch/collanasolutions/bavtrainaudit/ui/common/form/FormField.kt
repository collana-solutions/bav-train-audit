// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.ui.common.form

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalDateTime

/**
 * Type-safe description of a single form field.
 *
 * This is a UI-agnostic model that [CustomField] and related renderers use
 * to decide:
 * - What control to render (text field, number, select, time, …).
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
    open val required: Boolean = true,
    open val showError: Boolean = false,
    open val enabled: Boolean = true,
    open val maxWidth: Dp = 150.dp,
    open val outsideLabel: Boolean = true,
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
        override val required: Boolean = true,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
        override val outsideLabel: Boolean = true,
        val singleLine: Boolean = true,
        val showSearch: Boolean = false,
        val isPassword: Boolean = false,
    ) : FormField<String>(
        key,
        label,
        value,
        error,
        required,
        showError,
        enabled,
        maxWidth,
        outsideLabel
    )

    /**
     * Text field with two parts separated by a hyphen.
     *
     * Typical uses: codes like "CH-HOLCH" where first part has 1-3 capital letters
     * and second part has up to 10 capital letters.
     * [value] is the complete string including the hyphen separator (e.g., "CH-HOLCH").
     */
    data class TextSeparated(
        override val key: String,
        override val label: String,
        override val value: String,
        override val error: String? = null,
        override val required: Boolean = true,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 340.dp,
        override val outsideLabel: Boolean = true,
    ) : FormField<String>(
        key,
        label,
        value,
        error,
        required,
        showError,
        enabled,
        maxWidth,
        outsideLabel
    )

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
        override val required: Boolean = true,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
        override val outsideLabel: Boolean = true,

        ) : FormField<Int?>(
        key,
        label,
        value,
        error,
        required,
        showError,
        enabled,
        maxWidth,
        outsideLabel
    )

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
        override val required: Boolean = true,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
        override val outsideLabel: Boolean = true,
    ) : FormField<Float?>(
        key,
        label,
        value,
        error,
        required,
        showError,
        enabled,
        maxWidth,
        outsideLabel
    )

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
        override val required: Boolean = true,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
        override val outsideLabel: Boolean = true,
        val optionLabel: (TOption) -> String,
        val options: List<TOption>?,
        val maxLines: Int = 1,
    ) : FormField<TOption?>(
        key,
        label,
        value,
        error,
        required,
        showError,
        enabled,
        maxWidth,
        outsideLabel
    )

    /**
     * Searchable select / autocomplete field.
     *
     * Very similar to [Select], but the UI is expected to render:
     * - A text input used to filter [options].
     * - A list of filtered options to pick from.
     *
     * Behaviour expectations for the UI layer:
     * - The search text is *not* the stored [value]; [value] is still the chosen option.
     * - IME action should always be `Done` and hide the keyboard when pressed.
     *
     * [value] is nullable; `null` means "no selection".
     */
    data class SearchableSelect<TOption>(
        override val key: String,
        override val label: String,
        override val value: TOption?,
        override val error: String? = null,
        override val required: Boolean = true,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 150.dp,
        override val outsideLabel: Boolean = true,
        val optionLabel: (TOption) -> String,
        val options: List<TOption>?,
        val clearOnSelect: Boolean = false,
        val useNumericKeyboard: Boolean = false,
    ) : FormField<TOption?>(
        key,
        label,
        value,
        error,
        required,
        showError,
        enabled,
        maxWidth,
        outsideLabel
    )

    /**
     * Simple time field (hours + minutes).
     *
     * Intended for UIs that provide a lightweight hour/minute selector,
     * not a full-screen/system time picker.
     *
     * Typical UI behaviour:
     * - Two small selectors or dropdowns (HH, mm) or a compact custom control.
     * - [value] is nullable; `null` means "no time selected yet".
     */
    data class Time(
        override val key: String,
        override val label: String,
        override val value: LocalDateTime?,
        override val error: String? = null,
        override val required: Boolean = true,
        override val showError: Boolean = false,
        override val enabled: Boolean = true,
        override val maxWidth: Dp = 140.dp,
        override val outsideLabel: Boolean = true,

        ) : FormField<LocalDateTime?>(
        key,
        label,
        value,
        error,
        required,
        showError,
        enabled,
        maxWidth,
        outsideLabel,
    )
}