package org.beans

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

internal actual fun today(): String = NSDateFormatter().run {
    // Fixed locale, so a phone set to another calendar still gives a standard date.
    locale = NSLocale(localeIdentifier = "en_US_POSIX")
    dateFormat = "yyyy-MM-dd"
    stringFromDate(NSDate())
}
