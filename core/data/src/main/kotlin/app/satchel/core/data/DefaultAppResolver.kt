package app.satchel.core.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import app.satchel.core.model.DefaultAppRole

/** Finds the package that handles a standard phone function, preferring the user's default. */
internal class DefaultAppResolver(private val context: Context) {

    fun packageFor(role: DefaultAppRole): String? {
        val intent = intentFor(role)
        val pm = context.packageManager
        val candidates = pm.query(intent).map { it.activityInfo.packageName }
        // With no default set, resolveActivity returns the system chooser, which isn't a candidate.
        val preferred = pm.resolve(intent)?.activityInfo?.packageName
        return preferred?.takeIf { it in candidates } ?: candidates.firstOrNull()
    }

    /** Packages with a launcher activity for a standard category such as `APP_MESSAGING`. */
    fun packagesFor(category: String): Set<String> =
        context.packageManager.query(selector(category), flags = 0).map { it.activityInfo.packageName }.toSet()

    private fun intentFor(role: DefaultAppRole): Intent = when (role) {
        DefaultAppRole.PHONE -> Intent(Intent.ACTION_DIAL)
        DefaultAppRole.MESSAGES -> selector(Intent.CATEGORY_APP_MESSAGING)
        DefaultAppRole.CAMERA -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        DefaultAppRole.BROWSER -> selector(Intent.CATEGORY_APP_BROWSER)
        DefaultAppRole.GALLERY -> selector(Intent.CATEGORY_APP_GALLERY)
        DefaultAppRole.MAPS -> selector(Intent.CATEGORY_APP_MAPS)
        DefaultAppRole.EMAIL -> selector(Intent.CATEGORY_APP_EMAIL)
        DefaultAppRole.CALENDAR -> selector(Intent.CATEGORY_APP_CALENDAR)
        DefaultAppRole.CLOCK -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
        DefaultAppRole.CONTACTS -> selector(Intent.CATEGORY_APP_CONTACTS)
        DefaultAppRole.MUSIC -> selector(Intent.CATEGORY_APP_MUSIC)
        DefaultAppRole.STORE -> selector(Intent.CATEGORY_APP_MARKET)
        DefaultAppRole.SETTINGS -> Intent(Settings.ACTION_SETTINGS)
    }

    private fun selector(category: String) = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, category)

    private fun PackageManager.query(intent: Intent, flags: Int = FLAGS): List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            queryIntentActivities(intent, flags)
        }

    private fun PackageManager.resolve(intent: Intent): ResolveInfo? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            resolveActivity(intent, PackageManager.ResolveInfoFlags.of(FLAGS.toLong()))
        } else {
            @Suppress("DEPRECATION")
            resolveActivity(intent, FLAGS)
        }

    private companion object {
        const val FLAGS = PackageManager.MATCH_DEFAULT_ONLY
    }
}
