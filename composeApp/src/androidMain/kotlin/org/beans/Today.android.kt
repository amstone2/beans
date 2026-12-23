package org.beans

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// java.time needs Android 8, and the app supports Android 7.
internal actual fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
