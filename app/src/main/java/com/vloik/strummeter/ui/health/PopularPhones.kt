package com.vloik.strummeter.ui.health

/** A phone and the typical capacity of its battery, from the specifications of the maker. */
data class PhoneCapacity(val name: String, val typicalMah: Int)

/**
 * Examples for the design capacity dialog.
 * The first four are the best-selling Android phones in Q2 2026 (Counterpoint Research), the fifth is a Pixel.
 * The values are the "typical" capacities on samsung.com and store.google.com (checked in December 2026).
 * Galaxy A07 5G has 6000 mAh, so the name says "4G".
 */
val POPULAR_PHONES = listOf(
    PhoneCapacity("Samsung Galaxy S26 Ultra", 5000),
    PhoneCapacity("Samsung Galaxy A07 (4G)", 5000),
    PhoneCapacity("Samsung Galaxy A17", 5000),
    PhoneCapacity("Samsung Galaxy S26", 4300),
    PhoneCapacity("Google Pixel 10 Pro XL", 5200),
)
