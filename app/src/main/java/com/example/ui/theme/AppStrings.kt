package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage

@Immutable
data class SocietyStrings(
    val tagline: String,
    val greetingMorning: String,
    val navHome: String,
    val navDashboard: String,
    val navResidents: String,
    val navManagement: String,
    val navReports: String,
    val navServices: String,
    val navVisitors: String,
    val navEntries: String,
    val navHistory: String,
    val navNotices: String,
    val navProfile: String,
    val payNow: String,
    val approveEntry: String,
    val rejectEntry: String,
    val raiseComplaint: String,
    val facilityBooking: String,
    val quickServices: String,
    val quickActions: String,
    val emergencyContacts: String,
    val logout: String,
    val darkMode: String,
    val language: String,
    val notifications: String,
)

private val EnglishStrings = SocietyStrings(
    tagline = "Aapki Society, Aapka Digital Management.",
    greetingMorning = "Namaste",
    navHome = "Home",
    navDashboard = "Dashboard",
    navResidents = "Residents",
    navManagement = "Manage",
    navReports = "Reports",
    navServices = "Services",
    navVisitors = "Visitors",
    navEntries = "Entries",
    navHistory = "History",
    navNotices = "Notices",
    navProfile = "Profile",
    payNow = "View Dues",
    approveEntry = "Approve",
    rejectEntry = "Reject",
    raiseComplaint = "Raise Complaint",
    facilityBooking = "Facility Booking",
    quickServices = "Quick Services",
    quickActions = "Quick Actions",
    emergencyContacts = "Emergency Contacts",
    logout = "Logout",
    darkMode = "Dark Mode",
    language = "Language",
    notifications = "Notifications",
)

private val HinglishStrings = SocietyStrings(
    tagline = "Aapki Society, Aapka Digital Management.",
    greetingMorning = "Namaste ji",
    navHome = "Home",
    navDashboard = "Dashboard",
    navResidents = "Nivasi",
    navManagement = "Prabandhan",
    navReports = "Reports",
    navServices = "Suvidha",
    navVisitors = "Visitors",
    navEntries = "Andar",
    navHistory = "Itihaas",
    navNotices = "Soochna",
    navProfile = "Profile",
    payNow = "Dues Dekhein",
    approveEntry = "Approve Karein",
    rejectEntry = "Mana Karein",
    raiseComplaint = "Shikayat Darj",
    facilityBooking = "Facility Book",
    quickServices = "Zaroori Services",
    quickActions = "Turant Actions",
    emergencyContacts = "Emergency Number",
    logout = "Logout Karein",
    darkMode = "Dark Mode",
    language = "Bhasha / Language",
    notifications = "Alerts / Notices",
)

val LocalSocietyStrings = staticCompositionLocalOf { EnglishStrings }

fun stringsForLanguage(language: AppLanguage): SocietyStrings =
    if (language == AppLanguage.HI) HinglishStrings else EnglishStrings

object L {
    val strings: SocietyStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalSocietyStrings.current
}
