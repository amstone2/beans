package org.beans

import kotlin.time.Clock
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn

/** Today's date where the user is, as YYYY-MM-DD. */
internal fun today(): String = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone()).toString()
