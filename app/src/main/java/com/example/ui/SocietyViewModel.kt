package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.RolePreferences
import com.example.data.model.AppLanguage
import com.example.data.model.AppPrefsState
import com.example.data.model.BillStatus
import com.example.data.model.BookingStatus
import com.example.data.model.ComplaintStatus
import com.example.data.model.ComplaintTicket
import com.example.data.model.FacilityBookingItem
import com.example.data.model.FacilityItem
import com.example.data.model.FamilyMemberItem
import com.example.data.model.MaintenanceDue
import com.example.data.model.NoticeItem
import com.example.data.model.ResidentEntry
import com.example.data.model.Society
import com.example.data.model.SocietyMember
import com.example.data.model.StaffEntry
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VehicleItem
import com.example.data.model.VisitorEntry
import com.example.data.model.VisitorStatus
import com.example.data.repository.SocietyRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MonthlyCollectionPoint(
    val monthShort: String,
    val amount: Long
)

data class SocietyUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val prefs: AppPrefsState = AppPrefsState(),
    val userProfile: UserProfile? = null,
    val society: Society? = null,
    val members: List<SocietyMember> = emptyList(),
    val bills: List<MaintenanceDue> = emptyList(),
    val visitors: List<VisitorEntry> = emptyList(),
    val complaints: List<ComplaintTicket> = emptyList(),
    val notices: List<NoticeItem> = emptyList(),
    val residents: List<ResidentEntry> = emptyList(),
    val staff: List<StaffEntry> = emptyList(),
    val facilities: List<FacilityItem> = emptyList(),
    val bookings: List<FacilityBookingItem> = emptyList(),
    val familyMembers: List<FamilyMemberItem> = emptyList(),
    val vehicles: List<VehicleItem> = emptyList(),
) {
    val activeRole: UserRole get() = userProfile?.parsedRole ?: UserRole.RESIDENT
    val userName: String get() = userProfile?.displayName?.ifBlank { "Member" } ?: "Member"
    val userPhone: String get() = userProfile?.phone.orEmpty()
    val userEmail: String get() = userProfile?.email.orEmpty()
    val residentFlat: String get() = userProfile?.flatCode?.ifBlank { "FLAT" } ?: "FLAT"
    val societyName: String get() = society?.name?.ifBlank { "Apni Society" } ?: "Apni Society"
    val societyJoinCode: String get() = society?.joinCode.orEmpty()
    val societyId: String get() = userProfile?.societyId.orEmpty()
    val societyAdminUid: String get() = society?.adminUid.orEmpty()

    val residentBills: List<MaintenanceDue>
        get() = bills.filter { it.residentUid == userProfile?.userId || it.flatCode == residentFlat }

    val residentPendingBill: MaintenanceDue?
        get() = residentBills.firstOrNull { it.status == BillStatus.PENDING || it.status == BillStatus.OVERDUE }

    val residentPendingApprovals: List<VisitorEntry>
        get() = visitors.filter { it.status == VisitorStatus.PENDING_APPROVAL }

    val residentActivePasses: List<VisitorEntry>
        get() = visitors.filter { it.status == VisitorStatus.PRE_APPROVED || it.status == VisitorStatus.INSIDE }

    val residentComplaints: List<ComplaintTicket>
        get() = complaints

    val residentFamily: List<FamilyMemberItem>
        get() = familyMembers

    val residentVehicles: List<VehicleItem>
        get() = vehicles

    // Real society metrics computed purely from Firestore data
    val totalFlats: Int get() = (society?.totalFlats ?: 0L).toInt()
    val occupiedFlats: Int get() = residents.map { it.flatCode }.distinct().size
    val totalResidentsCount: Int
        get() = residents.sumOf { it.membersCount.toInt() }.ifZero { members.count { it.parsedRole == UserRole.RESIDENT } }

    val collectedTotal: Long get() = bills.filter { it.status == BillStatus.PAID }.sumOf { it.amount }
    val pendingDuesTotal: Long get() = bills.filter { it.status != BillStatus.PAID }.sumOf { it.amount }
    val pendingBillsCount: Int get() = bills.count { it.status != BillStatus.PAID }
    val openComplaintsCount: Int get() = complaints.count { it.status != ComplaintStatus.RESOLVED }
    val pendingBookingsCount: Int get() = bookings.count { it.status == BookingStatus.PENDING }
    val visitorsInsideCount: Int get() = visitors.count { it.status == VisitorStatus.INSIDE }
    val pendingApprovalsCount: Int get() = visitors.count { it.status == VisitorStatus.PENDING_APPROVAL }
    val todayVisitorsCount: Int get() = visitors.size

    // Real monthly collection trend derived strictly from PAID dues in Firestore
    val monthlyCollectionSeries: List<MonthlyCollectionPoint>
        get() = bills
            .filter { it.status == BillStatus.PAID }
            .groupBy { it.monthLabel.take(3).ifBlank { "Now" } }
            .map { (month, list) -> MonthlyCollectionPoint(month, list.sumOf { it.amount }) }
            .takeLast(6)
}

private fun Int.ifZero(fallback: () -> Int): Int = if (this == 0) fallback() else this

sealed interface PassCodeVerificationResult {
    data object Idle : PassCodeVerificationResult
    data class Verified(val pass: VisitorEntry) : PassCodeVerificationResult
    data class AlreadyUsed(val pass: VisitorEntry) : PassCodeVerificationResult
    data class NotFound(val code: String) : PassCodeVerificationResult
}

private data class SocietyDataA(
    val society: Society?,
    val members: List<SocietyMember>,
    val bills: List<MaintenanceDue>,
    val visitors: List<VisitorEntry>,
    val complaints: List<ComplaintTicket>
)

private data class SocietyDataB(
    val notices: List<NoticeItem>,
    val residents: List<ResidentEntry>,
    val staff: List<StaffEntry>,
    val facilities: List<FacilityItem>,
    val bookings: List<FacilityBookingItem>
)

@OptIn(ExperimentalCoroutinesApi::class)
class SocietyViewModel(
    private val currentUserId: String,
    private val repository: SocietyRepository,
    private val rolePreferences: RolePreferences
) : ViewModel() {

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val _passResult = MutableStateFlow<PassCodeVerificationResult>(PassCodeVerificationResult.Idle)
    val passResult: StateFlow<PassCodeVerificationResult> = _passResult.asStateFlow()

    private val _selectedPassForSheet = MutableStateFlow<VisitorEntry?>(null)
    val selectedPassForSheet: StateFlow<VisitorEntry?> = _selectedPassForSheet.asStateFlow()

    private val _selectedBillForSheet = MutableStateFlow<MaintenanceDue?>(null)
    val selectedBillForSheet: StateFlow<MaintenanceDue?> = _selectedBillForSheet.asStateFlow()

    private val _setupBusy = MutableStateFlow(false)
    val setupBusy: StateFlow<Boolean> = _setupBusy.asStateFlow()

    private val _setupError = MutableStateFlow<String?>(null)
    val setupError: StateFlow<String?> = _setupError.asStateFlow()

    private fun <T> Flow<T>.safeCatch(fallback: T): Flow<T> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(fallback)
    }

    private val profileFlow = repository.observeUserProfile(currentUserId)
        .safeCatch(null)

    private val familyFlow = repository.observeFamily(currentUserId).safeCatch(emptyList())
    private val vehiclesFlow = repository.observeVehicles(currentUserId).safeCatch(emptyList())

    private val workspaceDataFlow = profileFlow.flatMapLatest { profile ->
        if (profile == null || profile.societyId.isBlank()) {
            flowOf(Pair(SocietyDataA(null, emptyList(), emptyList(), emptyList(), emptyList()), SocietyDataB(emptyList(), emptyList(), emptyList(), emptyList(), emptyList())))
        } else {
            val sid = profile.societyId
            val role = profile.parsedRole
            val flowA = combine(
                repository.observeSociety(sid).safeCatch(null),
                repository.observeMembers(sid, role).safeCatch(emptyList()),
                repository.observeDues(sid, role).safeCatch(emptyList()),
                repository.observeVisitors(sid, role).safeCatch(emptyList()),
                repository.observeComplaints(sid, role).safeCatch(emptyList())
            ) { s, m, b, v, c -> SocietyDataA(s, m, b, v, c) }

            val flowB = combine(
                repository.observeNotices(sid).safeCatch(emptyList()),
                repository.observeResidents(sid, role).safeCatch(emptyList()),
                repository.observeStaff(sid, role).safeCatch(emptyList()),
                repository.observeFacilities(sid).safeCatch(emptyList()),
                repository.observeBookings(sid, role).safeCatch(emptyList())
            ) { n, r, st, f, bk -> SocietyDataB(n, r, st, f, bk) }

            combine(flowA, flowB) { a, b -> Pair(a, b) }
        }
    }

    val uiState: StateFlow<SocietyUiState> = combine(
        rolePreferences.prefsFlow,
        profileFlow,
        workspaceDataFlow,
        familyFlow,
        vehiclesFlow
    ) { prefs, profile, workspace, family, vehicles ->
        SocietyUiState(
            isLoading = false,
            prefs = prefs,
            userProfile = profile,
            society = workspace.first.society,
            members = workspace.first.members,
            bills = workspace.first.bills,
            visitors = workspace.first.visitors,
            complaints = workspace.first.complaints,
            notices = workspace.second.notices,
            residents = workspace.second.residents,
            staff = workspace.second.staff,
            facilities = workspace.second.facilities,
            bookings = workspace.second.bookings,
            familyMembers = family,
            vehicles = vehicles
        )
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(SocietyUiState(isLoading = false, errorMessage = (firestoreError ?: error).message ?: "Unable to sync society data."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SocietyUiState(isLoading = true)
    )

    // ---- Preferences ----
    fun completeOnboarding() { viewModelScope.launch { rolePreferences.completeOnboarding() } }
    fun setDarkMode(enabled: Boolean) { viewModelScope.launch { rolePreferences.setDarkMode(enabled) } }
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            rolePreferences.setLanguage(language)
            _snackbarMessage.emit("Language set to ${language.label}")
        }
    }
    fun setNotificationPref(key: String, enabled: Boolean) { viewModelScope.launch { rolePreferences.setNotificationPref(key, enabled) } }
    fun clearSetupError() { _setupError.value = null }

    // ---- Society Sign-Up / Join ----
    fun createSociety(societyName: String, city: String, totalFlats: Int, adminName: String, phone: String) {
        viewModelScope.launch {
            _setupBusy.value = true
            _setupError.value = null
            repository.createSociety(societyName, city, totalFlats, adminName, phone)
                .onSuccess { _snackbarMessage.emit("Society created successfully!") }
                .onFailure { _setupError.value = it.message ?: "Failed to create society." }
            _setupBusy.value = false
        }
    }

    fun joinSociety(joinCode: String, role: UserRole, fullName: String, phone: String, flatCode: String, gateShift: String) {
        viewModelScope.launch {
            _setupBusy.value = true
            _setupError.value = null
            repository.joinSociety(joinCode, role, fullName, phone, flatCode, gateShift)
                .onSuccess { _snackbarMessage.emit("Welcome to your society workspace!") }
                .onFailure { _setupError.value = it.message ?: "Failed to join society." }
            _setupBusy.value = false
        }
    }

    // ---- Sheets ----
    fun showPassSheet(pass: VisitorEntry?) { _selectedPassForSheet.value = pass }
    fun showBillSheet(bill: MaintenanceDue?) { _selectedBillForSheet.value = bill }

    // ---- Maintenance Dues (Admin-only write & payment status update) ----
    fun createDue(
        residentUidInput: String,
        flatCode: String,
        residentName: String,
        monthLabel: String,
        baseAmount: Long,
        sinkingFund: Long,
        waterCharge: Long,
        parkingCharge: Long
    ) {
        val sid = uiState.value.societyId.ifBlank { return }
        val resolvedUid = residentUidInput.ifBlank {
            uiState.value.members.firstOrNull { it.flatCode.equals(flatCode.trim(), ignoreCase = true) }?.userId.orEmpty()
        }
        viewModelScope.launch {
            val dueMillis = System.currentTimeMillis() + 10L * 24 * 60 * 60 * 1000
            repository.createDue(
                societyId = sid,
                residentUid = resolvedUid,
                flatCode = flatCode,
                residentName = residentName,
                monthLabel = monthLabel,
                maintenanceBase = baseAmount,
                sinkingFund = sinkingFund,
                waterCharge = waterCharge,
                parkingCharge = parkingCharge,
                dueDateMillis = dueMillis
            ).onSuccess {
                _snackbarMessage.emit("Due added for Flat ${flatCode.uppercase()} ($monthLabel)")
            }.onFailure {
                _snackbarMessage.emit(it.message ?: "Unable to add due.")
            }
        }
    }

    fun updateDueStatusByAdmin(due: MaintenanceDue, newStatus: String, receiptRef: String, note: String) {
        val sid = uiState.value.societyId.ifBlank { return }
        if (uiState.value.activeRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.updateDueStatusByAdmin(sid, due.id, newStatus, receiptRef, note)
                .onSuccess {
                    _selectedBillForSheet.value = null
                    _snackbarMessage.emit("Flat ${due.flatCode} marked $newStatus")
                }
                .onFailure {
                    _snackbarMessage.emit(it.message ?: "Unable to update payment status.")
                }
        }
    }

    // ---- Visitors (QR / PassCode — NO login OTP) ----
    fun generateGuestPass(name: String, phone: String, visitorType: String, vendorOrCompany: String, vehicleNumber: String) {
        val st = uiState.value
        if (st.societyId.isBlank()) return
        viewModelScope.launch {
            repository.createVisitorPass(
                societyId = st.societyId,
                adminUid = st.societyAdminUid,
                residentUid = currentUserId,
                name = name,
                phone = phone,
                flatCode = st.residentFlat,
                visitorType = visitorType,
                vendorOrCompany = vendorOrCompany,
                vehicleNumber = vehicleNumber,
                purpose = vendorOrCompany.ifBlank { visitorType },
                status = VisitorStatus.PRE_APPROVED,
                approvedBy = st.userName
            ).onSuccess { pass ->
                _selectedPassForSheet.value = pass
                _snackbarMessage.emit("QR Pass created • Code ${pass.passCode}")
            }.onFailure {
                _snackbarMessage.emit(it.message ?: "Failed to create pass.")
            }
        }
    }

    fun logGuardEntry(
        name: String,
        phone: String,
        flatCode: String,
        visitorType: String,
        vendorOrCompany: String,
        vehicleNumber: String,
        needsApproval: Boolean
    ) {
        val st = uiState.value
        if (st.societyId.isBlank()) return
        val matchedUid = st.members.firstOrNull { it.flatCode.equals(flatCode.trim(), ignoreCase = true) }?.userId.orEmpty()
        viewModelScope.launch {
            val status = if (needsApproval) VisitorStatus.PENDING_APPROVAL else VisitorStatus.INSIDE
            repository.createVisitorPass(
                societyId = st.societyId,
                adminUid = st.societyAdminUid,
                residentUid = matchedUid,
                name = name,
                phone = phone,
                flatCode = flatCode,
                visitorType = visitorType,
                vendorOrCompany = vendorOrCompany,
                vehicleNumber = vehicleNumber,
                purpose = vendorOrCompany.ifBlank { visitorType },
                status = status,
                approvedBy = if (needsApproval) "" else st.userName
            ).onSuccess { pass ->
                _snackbarMessage.emit(if (needsApproval) "Approval sent to $flatCode" else "Entry logged for ${pass.name}")
            }.onFailure {
                _snackbarMessage.emit(it.message ?: "Failed to log entry.")
            }
        }
    }

    fun approveVisitor(pass: VisitorEntry) {
        val st = uiState.value
        viewModelScope.launch {
            repository.updateVisitorStatus(st.societyId, pass.id, VisitorStatus.INSIDE, st.userName)
                .onSuccess { _snackbarMessage.emit("Approved ${pass.name}") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to approve visitor.") }
        }
    }

    fun denyVisitor(pass: VisitorEntry) {
        val st = uiState.value
        viewModelScope.launch {
            repository.updateVisitorStatus(st.societyId, pass.id, VisitorStatus.DENIED, st.userName)
                .onSuccess { _snackbarMessage.emit("Rejected ${pass.name}") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to reject visitor.") }
        }
    }

    fun markVisitorExited(pass: VisitorEntry) {
        val st = uiState.value
        viewModelScope.launch {
            repository.updateVisitorStatus(st.societyId, pass.id, VisitorStatus.EXITED)
                .onSuccess { _snackbarMessage.emit("${pass.name} marked exited") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to mark exit.") }
        }
    }

    fun verifyPassCode(code: String) {
        val clean = code.trim().uppercase()
        val found = uiState.value.visitors.firstOrNull {
            it.passCode.equals(clean, ignoreCase = true) ||
                it.passCode.removePrefix("GP-").equals(clean, ignoreCase = true)
        }
        _passResult.value = when {
            found == null -> PassCodeVerificationResult.NotFound(clean)
            found.status == VisitorStatus.EXITED || found.status == VisitorStatus.DENIED -> PassCodeVerificationResult.AlreadyUsed(found)
            else -> {
                approveVisitor(found)
                PassCodeVerificationResult.Verified(found)
            }
        }
    }

    fun clearPassResult() { _passResult.value = PassCodeVerificationResult.Idle }

    // ---- Complaints ----
    fun raiseComplaint(category: String, title: String, description: String, priority: String, photoUri: String?) {
        val st = uiState.value
        if (st.societyId.isBlank()) return
        viewModelScope.launch {
            repository.raiseComplaint(st.societyId, st.societyAdminUid, st.residentFlat, st.userName, category, title, description, priority, photoUri)
                .onSuccess { ticket -> _snackbarMessage.emit("Complaint submitted • $ticket") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to submit complaint.") }
        }
    }

    fun advanceComplaint(complaint: ComplaintTicket, nextStatus: String, staffName: String) {
        val st = uiState.value
        viewModelScope.launch {
            repository.advanceComplaint(st.societyId, complaint.id, nextStatus, staffName)
                .onSuccess { _snackbarMessage.emit("${complaint.ticketId} updated") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to update complaint.") }
        }
    }

    // ---- Notices ----
    fun publishNotice(title: String, body: String, category: String, pinned: Boolean) {
        val st = uiState.value
        viewModelScope.launch {
            repository.publishNotice(st.societyId, title, body, category, st.userName, pinned)
                .onSuccess { _snackbarMessage.emit("Notice posted to society board") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to post notice.") }
        }
    }

    fun deleteNotice(notice: NoticeItem) {
        val st = uiState.value
        viewModelScope.launch {
            repository.deleteNotice(st.societyId, notice.id)
                .onSuccess { _snackbarMessage.emit("Notice deleted") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to delete notice.") }
        }
    }

    // ---- Residents, Staff & Facilities ----
    fun addResident(flatCode: String, wing: String, name: String, phone: String, occupancyType: String, members: Int) {
        val st = uiState.value
        viewModelScope.launch {
            repository.addResident(st.societyId, flatCode, wing, name, phone, occupancyType, members)
                .onSuccess { _snackbarMessage.emit("Resident added • Flat ${flatCode.uppercase()}") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to add resident.") }
        }
    }

    fun addStaff(name: String, role: String, phone: String, shift: String) {
        val st = uiState.value
        viewModelScope.launch {
            repository.addStaff(st.societyId, name, role, phone, shift)
                .onSuccess { _snackbarMessage.emit("Staff member $name added") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to add staff.") }
        }
    }

    fun toggleStaffDuty(staff: StaffEntry) {
        val st = uiState.value
        viewModelScope.launch {
            repository.toggleStaffDuty(st.societyId, staff.id, !staff.onDuty)
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to update shift status.") }
        }
    }

    fun addFacility(name: String, category: String, capacity: String, openHours: String, rules: String, feeNote: String) {
        val st = uiState.value
        viewModelScope.launch {
            repository.addFacility(st.societyId, name, category, capacity, openHours, rules, feeNote)
                .onSuccess { _snackbarMessage.emit("Facility $name added") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to add facility.") }
        }
    }

    fun requestBooking(facility: FacilityItem, dateLabel: String, timeSlot: String) {
        val st = uiState.value
        viewModelScope.launch {
            repository.requestBooking(st.societyId, st.societyAdminUid, facility, st.residentFlat, st.userName, dateLabel, timeSlot)
                .onSuccess { _snackbarMessage.emit("Booking requested for ${facility.name}") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to request booking.") }
        }
    }

    fun approveBooking(booking: FacilityBookingItem) {
        val st = uiState.value
        viewModelScope.launch {
            repository.updateBookingStatus(st.societyId, booking.id, BookingStatus.APPROVED)
                .onSuccess { _snackbarMessage.emit("Booking approved") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to approve booking.") }
        }
    }

    fun rejectBooking(booking: FacilityBookingItem) {
        val st = uiState.value
        viewModelScope.launch {
            repository.updateBookingStatus(st.societyId, booking.id, BookingStatus.REJECTED)
                .onSuccess { _snackbarMessage.emit("Booking rejected") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to reject booking.") }
        }
    }

    // ---- Private Family & Vehicles ----
    fun addFamilyMember(name: String, relation: String, age: Int, phone: String) {
        viewModelScope.launch {
            repository.addFamilyMember(uiState.value.residentFlat, name, relation, age, phone)
                .onSuccess { _snackbarMessage.emit("$name added") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to add member.") }
        }
    }

    fun deleteFamilyMember(member: FamilyMemberItem) {
        viewModelScope.launch {
            repository.deleteFamilyMember(member.id)
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to delete member.") }
        }
    }

    fun addVehicle(type: String, model: String, plate: String, slot: String) {
        viewModelScope.launch {
            repository.addVehicle(uiState.value.residentFlat, type, model, plate, slot)
                .onSuccess { _snackbarMessage.emit("Vehicle ${plate.uppercase()} added") }
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to add vehicle.") }
        }
    }

    fun deleteVehicle(vehicle: VehicleItem) {
        viewModelScope.launch {
            repository.deleteVehicle(vehicle.id)
                .onFailure { _snackbarMessage.emit(it.message ?: "Failed to delete vehicle.") }
        }
    }
}
