package com.example.data.model

enum class UserRole(
    val displayLabel: String,
    val subtitle: String,
    val badgeCode: String
) {
    ADMIN(
        displayLabel = "Admin",
        subtitle = "Managing Committee",
        badgeCode = "ADMIN"
    ),
    RESIDENT(
        displayLabel = "Resident",
        subtitle = "Flat Member",
        badgeCode = "FLAT"
    ),
    GUARD(
        displayLabel = "Security",
        subtitle = "Main Gate Desk",
        badgeCode = "GATE"
    );

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: RESIDENT
    }
}

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    HI("HI", "Hinglish / हिन्दी")
}

object BillStatus {
    const val PENDING = "PENDING"
    const val OVERDUE = "OVERDUE"
    const val PAID = "PAID"
}

object VisitorStatus {
    const val PENDING_APPROVAL = "PENDING_APPROVAL"
    const val PRE_APPROVED = "PRE_APPROVED"
    const val INSIDE = "INSIDE"
    const val EXITED = "EXITED"
    const val DENIED = "DENIED"
}

object VisitorType {
    const val GUEST = "GUEST"
    const val DELIVERY = "DELIVERY"
    const val CAB = "CAB"
    const val SERVICE = "SERVICE"
}

object ComplaintStatus {
    const val SUBMITTED = "SUBMITTED"
    const val UNDER_REVIEW = "UNDER_REVIEW"
    const val IN_PROGRESS = "IN_PROGRESS"
    const val RESOLVED = "RESOLVED"

    val orderedStages = listOf(SUBMITTED, UNDER_REVIEW, IN_PROGRESS, RESOLVED)
}

object ComplaintPriority {
    const val HIGH = "HIGH"
    const val NORMAL = "NORMAL"
    const val LOW = "LOW"
}

object NoticeCategory {
    const val IMPORTANT = "IMPORTANT"
    const val ANNOUNCEMENT = "ANNOUNCEMENT"
    const val FESTIVAL = "FESTIVAL"
    const val MAINTENANCE = "MAINTENANCE"
    const val EMERGENCY = "EMERGENCY"
}

object BookingStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
}

data class AppPrefsState(
    val onboardingCompleted: Boolean = false,
    val darkModeEnabled: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val notifVisitors: Boolean = true,
    val notifBills: Boolean = true,
    val notifNotices: Boolean = true,
)
