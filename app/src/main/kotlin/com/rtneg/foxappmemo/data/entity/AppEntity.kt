package com.rtneg.foxappmemo.data.entity

import androidx.annotation.StringRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rtneg.foxappmemo.R
import kotlinx.serialization.Serializable

enum class AppRating(val value: Int, @StringRes val labelResId: Int) {
    // Legacy 3-tier ratings kept for the uninstall notification quick actions.
    // Values 1/2/3 remain valid and map to 0.5/1.0/1.5 stars in the new scheme.
    NOT_FOR_ME(1, R.string.rating_not_for_me),
    NORMAL(2, R.string.rating_normal),
    LIKE(3, R.string.rating_like);

    companion object {
        fun fromValue(value: Int?): AppRating? = entries.firstOrNull { it.value == value }
        /** Convert a stored half-star-unit rating (2..10) to a display string like "3.5". */
        fun starsText(value: Int?): String? {
            if (value == null) return null
            val stars = value / 2.0
            return if (stars % 1.0 == 0.0) stars.toInt().toString() else stars.toString()
        }
    }
}

enum class AppStatus(val label: String, @StringRes val labelResId: Int) {
    WISHLIST("wishlist", R.string.status_wishlist),
    TRYING("trying", R.string.status_trying),
    ONGOING("ongoing", R.string.status_ongoing),
    MAIN("main", R.string.status_main),
    TO_UNINSTALL("to_uninstall", R.string.status_to_uninstall),
    UNINSTALLED("uninstalled", R.string.status_uninstalled),
    RECONSIDER("reconsider", R.string.status_reconsider),
    BLACKLIST("blacklist", R.string.status_blacklist);

    companion object {
        fun fromLabel(label: String): AppStatus =
            when (label) {
                // "avoid" was removed; fold legacy records into BLACKLIST.
                "avoid" -> BLACKLIST
                else -> entries.firstOrNull { it.label == label } ?: TRYING
            }

        /** Statuses whose app is not (or should not be) launched from a card tap. */
        fun isInactive(statusLabel: String): Boolean =
            fromLabel(statusLabel) in setOf(UNINSTALLED, TO_UNINSTALL)
    }
}

@Serializable
@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey
    val packageName: String,
    val appName: String,
    val installDate: Long? = null,
    val uninstallDate: Long? = null,
    val lastUsedDate: Long? = null,
    /** Rating as [AppRating.value] (1=自分向きじゃない, 2=ふつう, 3=好き), null if not rated */
    val rating: Int? = null,
    /** Stored as the [AppStatus.label] string */
    val status: String = AppStatus.TRYING.label,
    val memo: String? = null,
)
