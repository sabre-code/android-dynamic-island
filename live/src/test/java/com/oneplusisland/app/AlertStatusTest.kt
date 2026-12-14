package com.oneplusisland.app

import org.junit.Assert.assertEquals
import org.junit.Test

class AlertStatusTest {
    @Test fun offOverridesStaleNotification() = assertEquals(AlertStatus.OFF, status(false,true,true,true))
    @Test fun permissionDenied() = assertEquals(AlertStatus.BLOCKED, status(true,false,false,null))
    @Test fun promotionDisabled() = assertEquals(AlertStatus.DISABLED, status(true,true,false,false))
    @Test fun dismissed() = assertEquals(AlertStatus.MISSING, status(true,true,true,null))
    @Test fun requestAloneIsInsufficient() = assertEquals(AlertStatus.ORDINARY, status(true,true,true,false))
    @Test fun confirmedBySystem() = assertEquals(AlertStatus.PROMOTED, status(true,true,true,true))
}
