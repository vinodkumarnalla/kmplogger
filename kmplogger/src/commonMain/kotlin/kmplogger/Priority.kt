package kmplogger

/**
 * Log priorities. Values match `android.util.Log` so they can be passed to Android APIs unchanged.
 */
public object Priority {
  public const val VERBOSE: Int = 2
  public const val DEBUG: Int = 3
  public const val INFO: Int = 4
  public const val WARN: Int = 5
  public const val ERROR: Int = 6
  public const val ASSERT: Int = 7
}
