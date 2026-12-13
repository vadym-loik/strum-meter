package com.vloik.strummeter.ui.health

import com.vloik.strummeter.data.DESIGN_CAPACITY_RANGE_MAH

/** What the user typed in the design capacity field. */
sealed interface CapacityInput {
    /** An empty field removes the saved value. */
    data object Empty : CapacityInput
    data class Valid(val mah: Int) : CapacityInput
    data object Invalid : CapacityInput
}

fun parseCapacityInput(text: String): CapacityInput {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return CapacityInput.Empty
    val mah = trimmed.toIntOrNull() ?: return CapacityInput.Invalid
    return if (mah in DESIGN_CAPACITY_RANGE_MAH) CapacityInput.Valid(mah) else CapacityInput.Invalid
}
