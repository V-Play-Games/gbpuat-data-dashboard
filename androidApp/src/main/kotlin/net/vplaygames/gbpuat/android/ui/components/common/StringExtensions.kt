package net.vplaygames.gbpuat.android.ui.components.common

fun String.capitalizeCompat(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
