package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val societyId: String = "",
    val role: String = UserRole.RESIDENT.name,
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val flatCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class SocietyCode(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val societyName: String = "",
    val adminUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Society(
    @DocumentId val id: String = "",
    val name: String = "",
    val city: String = "",
    val joinCode: String = "",
    val totalFlats: Long = 0L,
    val adminUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SocietyMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val role: String = UserRole.RESIDENT.name,
    val displayName: String = "",
    val phone: String = "",
    val flatCode: String = "",
    val gateShift: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class MaintenanceDue(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val residentUid: String = "",
    val flatCode: String = "",
    val residentName: String = "",
    val monthLabel: String = "",
    val amount: Long = 0L,
    val maintenanceBase: Long = 0L,
    val sinkingFund: Long = 0L,
    val waterCharge: Long = 0L,
    val parkingCharge: Long = 0L,
    val dueDateMillis: Long = 0L,
    val status: String = BillStatus.PENDING,
    val paidAtMillis: Long? = null,
    val receiptRef: String? = null,
    val updatedByNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VisitorEntry(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val createdByUid: String = "",
    val residentUid: String = "",
    val name: String = "",
    val phone: String = "",
    val flatCode: String = "",
    val visitorType: String = VisitorType.GUEST,
    val vendorOrCompany: String = "",
    val vehicleNumber: String? = null,
    val purpose: String = "",
    val passCode: String = "",
    val status: String = VisitorStatus.PENDING_APPROVAL,
    val entryAtMillis: Long? = null,
    val exitAtMillis: Long? = null,
    val approvedBy: String? = null,
    val gateName: String = "Main Gate 1",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ComplaintTicket(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val userId: String = "",
    val ticketId: String = "",
    val flatCode: String = "",
    val raisedBy: String = "",
    val category: String = "",
    val title: String = "",
    val description: String = "",
    val priority: String = ComplaintPriority.NORMAL,
    val status: String = ComplaintStatus.SUBMITTED,
    val assignedStaff: String = "Unassigned",
    val photoUri: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoticeItem(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = NoticeCategory.ANNOUNCEMENT,
    val author: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResidentEntry(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val flatCode: String = "",
    val wing: String = "",
    val name: String = "",
    val phone: String = "",
    val occupancyType: String = "OWNER",
    val membersCount: Long = 1L,
    val vehiclesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffEntry(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val name: String = "",
    val role: String = "",
    val phone: String = "",
    val shift: String = "",
    val onDuty: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FacilityItem(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val name: String = "",
    val category: String = "Events",
    val capacity: String = "",
    val openHours: String = "",
    val rules: String = "",
    val feeNote: String = "Included",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FacilityBookingItem(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val adminUid: String = "",
    val userId: String = "",
    val facilityId: String = "",
    val facilityName: String = "",
    val flatCode: String = "",
    val bookedBy: String = "",
    val dateLabel: String = "",
    val timeSlot: String = "",
    val status: String = BookingStatus.PENDING,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyMemberItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val flatCode: String = "",
    val name: String = "",
    val relation: String = "",
    val age: Long = 0L,
    val phone: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VehicleItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val flatCode: String = "",
    val type: String = "Car",
    val model: String = "",
    val plateNumber: String = "",
    val parkingSlot: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
