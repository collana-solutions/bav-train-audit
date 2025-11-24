package ch.collanasolutions.bavtrainaudit.ui.common.form

sealed class FormField<T>(
    open val key: String,
    open val label: String,
    open val value: T,
    open val error: String? = null,
    open val required: Boolean = false,
) {

    data class Text(
        override val key: String,
        override val label: String,
        override val value: String,
        override val error: String? = null,
        override val required: Boolean = false,
        val singleLine: Boolean = true,
    ) : FormField<String>(key, label, value, error, required)

    data class IntNumber(
        override val key: String,
        override val label: String,
        override val value: Int?,
        override val error: String? = null,
        override val required: Boolean = false,
    ) : FormField<Int?>(key, label, value, error, required)

    data class FloatNumber(
        override val key: String,
        override val label: String,
        override val value: Float?,
        override val error: String? = null,
        override val required: Boolean = false,
    ) : FormField<Float?>(key, label, value, error, required)

    data class BooleanField(
        override val key: String,
        override val label: String,
        override val value: Boolean,
        override val error: String? = null,
        override val required: Boolean = false,
    ) : FormField<Boolean>(key, label, value, error, required)

    data class Select<TOption>(
        override val key: String,
        override val label: String,
        override val value: TOption?,
        override val error: String? = null,
        override val required: Boolean = false,
        val options: List<TOption>?,
        val optionLabel: (TOption) -> String,
    ) : FormField<TOption?>(key, label, value, error, required)
}