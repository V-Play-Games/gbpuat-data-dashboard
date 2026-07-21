package net.vplaygames.gbpuat.ui.components.common

fun String.capitalizeCompat(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
