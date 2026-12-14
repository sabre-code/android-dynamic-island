package com.oneplusisland.app

enum class AlertStatus { OFF, BLOCKED, MISSING, DISABLED, ORDINARY, PROMOTED }

fun status(enabled: Boolean, canNotify: Boolean, canPromote: Boolean, promoted: Boolean?): AlertStatus =
    when {
        !enabled -> AlertStatus.OFF
        !canNotify -> AlertStatus.BLOCKED
        !canPromote -> AlertStatus.DISABLED
        promoted == null -> AlertStatus.MISSING
        promoted -> AlertStatus.PROMOTED
        else -> AlertStatus.ORDINARY
    }
