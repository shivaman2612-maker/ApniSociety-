package com.example.data.repository

import android.content.Context
import com.example.R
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
import com.example.data.model.SocietyCode
import com.example.data.model.SocietyMember
import com.example.data.model.StaffEntry
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VehicleItem
import com.example.data.model.VisitorEntry
import com.example.data.model.VisitorStatus
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.util.Formatters
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class SocietyRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing Apni Society.")

    private fun generateJoinCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (1..4).map { chars[Random.nextInt(chars.length)] }.joinToString("")
        return "AS-$suffix"
    }

    private fun <T : Any> observeQuery(
        query: Query,
        clazz: Class<T>,
        path: String,
        uid: String,
        sorter: (List<T>) -> List<T> = { it }
    ): Flow<List<T>> = query.snapshots()
        .map { snapshot ->
            sorter(snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, OperationType.LIST, path)
            }
            throw error
        }

    // ---- User Profile & Society Onboarding ----

    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val toLog = firestoreError ?: (error as? Exception)
                if (toLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(toLog, OperationType.GET, "users/$uid")
                }
                throw error
            }

    fun observeSociety(societyId: String): Flow<Society?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("societies").document(societyId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(Society::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, "societies/$societyId")
                    }
                    throw error
                }
        )
    }

    suspend fun createSociety(
        societyName: String,
        city: String,
        totalFlats: Int,
        adminName: String,
        phone: String
    ): Result<UserProfile> {
        var path = "societies"
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email.orEmpty().take(160)
            val cleanSociety = societyName.trim().take(120)
            val cleanCity = city.trim().take(120)
            val cleanName = adminName.trim().take(100)
            val cleanPhone = phone.filter { it.isDigit() }.take(15)
            val flats = totalFlats.coerceIn(1, 5000)

            require(cleanSociety.length >= 2) { "Society name must be at least 2 characters." }
            require(cleanCity.length >= 2) { "City / locality must be at least 2 characters." }
            require(cleanName.isNotBlank()) { "Please enter your full name." }

            val joinCode = generateJoinCode()
            val societyRef = db.collection("societies").document()
            path = societyRef.path

            val societyPayload = mapOf(
                "name" to cleanSociety,
                "city" to cleanCity,
                "joinCode" to joinCode,
                "totalFlats" to flats,
                "adminUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // Write society first so security rule get() on societyDoc(societyId) succeeds cleanly
            societyRef.set(societyPayload).await()

            val codeRef = db.collection("societyCodes").document(joinCode)
            path = codeRef.path
            codeRef.set(
                mapOf(
                    "societyId" to societyRef.id,
                    "societyName" to cleanSociety,
                    "adminUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val memberRef = societyRef.collection("members").document(uid)
            path = memberRef.path
            memberRef.set(
                mapOf(
                    "userId" to uid,
                    "societyId" to societyRef.id,
                    "adminUid" to uid,
                    "role" to UserRole.ADMIN.name,
                    "displayName" to cleanName,
                    "phone" to cleanPhone,
                    "flatCode" to "ADMIN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.set(
                mapOf(
                    "userId" to uid,
                    "societyId" to societyRef.id,
                    "role" to UserRole.ADMIN.name,
                    "displayName" to cleanName,
                    "email" to email,
                    "phone" to cleanPhone,
                    "flatCode" to "ADMIN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    societyId = societyRef.id,
                    role = UserRole.ADMIN.name,
                    displayName = cleanName,
                    email = email,
                    phone = cleanPhone,
                    flatCode = "ADMIN"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun joinSociety(
        joinCodeInput: String,
        role: UserRole,
        fullName: String,
        phone: String,
        flatCode: String,
        gateShift: String
    ): Result<UserProfile> {
        var path = "societyCodes"
        return try {
            val uid = requireUserId()
            val safeRole = if (role == UserRole.GUARD) UserRole.GUARD else UserRole.RESIDENT
            val cleanCode = joinCodeInput.trim().uppercase()
            val cleanName = fullName.trim().take(100)
            val cleanPhone = phone.filter { it.isDigit() }.take(15)
            val cleanFlat = if (safeRole == UserRole.GUARD) "GATE-1" else flatCode.trim().uppercase().take(20)
            val cleanShift = gateShift.trim().take(80)
            val email = auth.currentUser?.email.orEmpty().take(160)

            require(cleanCode.matches(Regex("^[A-Z0-9\\-]{4,16}$"))) { "Enter a valid Society Join Code (e.g., AS-4F8K)." }
            require(cleanName.isNotBlank()) { "Please enter your full name." }
            require(cleanFlat.isNotBlank()) { "Please enter your flat number." }

            path = "societyCodes/$cleanCode"
            val codeSnap = db.collection("societyCodes").document(cleanCode).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("No society found with code $cleanCode. Ask your Admin for the correct code."))
            }
            val codeDoc = codeSnap.toObject(SocietyCode::class.java)
                ?: return Result.failure(IllegalStateException("Invalid society join code record."))

            if (codeDoc.adminUid == uid) {
                return Result.failure(IllegalStateException("You are already the Admin of this society."))
            }

            val memberRef = db.collection("societies").document(codeDoc.societyId)
                .collection("members").document(uid)
            path = memberRef.path
            val memberPayload = mapOf(
                "userId" to uid,
                "societyId" to codeDoc.societyId,
                "adminUid" to codeDoc.adminUid,
                "role" to safeRole.name,
                "displayName" to cleanName,
                "phone" to cleanPhone,
                "flatCode" to cleanFlat,
                "gateShift" to cleanShift.ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            memberRef.set(memberPayload).await()

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.set(
                mapOf(
                    "userId" to uid,
                    "societyId" to codeDoc.societyId,
                    "role" to safeRole.name,
                    "displayName" to cleanName,
                    "email" to email,
                    "phone" to cleanPhone,
                    "flatCode" to cleanFlat,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    societyId = codeDoc.societyId,
                    role = safeRole.name,
                    displayName = cleanName,
                    email = email,
                    phone = cleanPhone,
                    flatCode = cleanFlat
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Scoped Realtime Observers ----

    fun observeMembers(societyId: String, role: UserRole): Flow<List<SocietyMember>> = flow {
        val uid = requireUserId()
        val col = db.collection("societies").document(societyId).collection("members")
        val query = if (role == UserRole.ADMIN) col.whereEqualTo("adminUid", uid) else col.whereEqualTo("userId", uid)
        emitAll(observeQuery(query, SocietyMember::class.java, col.path, uid) { list ->
            list.sortedBy { it.flatCode }
        })
    }

    fun observeDues(societyId: String, role: UserRole): Flow<List<MaintenanceDue>> = flow {
        val uid = requireUserId()
        val col = db.collection("societies").document(societyId).collection("dues")
        val query = if (role == UserRole.ADMIN) col.whereEqualTo("adminUid", uid) else col.whereEqualTo("residentUid", uid)
        emitAll(observeQuery(query, MaintenanceDue::class.java, col.path, uid) { list ->
            list.sortedByDescending { it.dueDateMillis }
        })
    }

    fun observeVisitors(societyId: String, role: UserRole): Flow<List<VisitorEntry>> = flow {
        val uid = requireUserId()
        val col = db.collection("societies").document(societyId).collection("visitors")
        val query = when (role) {
            UserRole.ADMIN -> col.whereEqualTo("adminUid", uid)
            UserRole.GUARD -> col
            UserRole.RESIDENT -> col.whereEqualTo("residentUid", uid)
        }
        emitAll(observeQuery(query, VisitorEntry::class.java, col.path, uid) { list ->
            list.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        })
    }

    fun observeComplaints(societyId: String, role: UserRole): Flow<List<ComplaintTicket>> = flow {
        val uid = requireUserId()
        val col = db.collection("societies").document(societyId).collection("complaints")
        val query = if (role == UserRole.ADMIN) col.whereEqualTo("adminUid", uid) else col.whereEqualTo("userId", uid)
        emitAll(observeQuery(query, ComplaintTicket::class.java, col.path, uid) { list ->
            list.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        })
    }

    fun observeNotices(societyId: String): Flow<List<NoticeItem>> = flow {
        val uid = requireUserId()
        val col = db.collection("societies").document(societyId).collection("notices")
        emitAll(observeQuery(col, NoticeItem::class.java, col.path, uid) { list ->
            list.sortedWith(compareByDescending<NoticeItem> { it.pinned }.thenByDescending { it.createdAt?.toDate()?.time ?: 0L })
        })
    }

    fun observeResidents(societyId: String, role: UserRole): Flow<List<ResidentEntry>> = flow {
        val uid = requireUserId()
        if (role != UserRole.ADMIN) {
            emit(emptyList())
            return@flow
        }
        val col = db.collection("societies").document(societyId).collection("residents")
        val query = col.whereEqualTo("adminUid", uid)
        emitAll(observeQuery(query, ResidentEntry::class.java, col.path, uid) { list ->
            list.sortedBy { it.flatCode }
        })
    }

    fun observeStaff(societyId: String, role: UserRole): Flow<List<StaffEntry>> = flow {
        val uid = requireUserId()
        if (role != UserRole.ADMIN) {
            emit(emptyList())
            return@flow
        }
        val col = db.collection("societies").document(societyId).collection("staff")
        val query = col.whereEqualTo("adminUid", uid)
        emitAll(observeQuery(query, StaffEntry::class.java, col.path, uid) { list ->
            list.sortedBy { it.name }
        })
    }

    fun observeFacilities(societyId: String): Flow<List<FacilityItem>> = flow {
        val uid = requireUserId()
        val col = db.collection("societies").document(societyId).collection("facilities")
        emitAll(observeQuery(col, FacilityItem::class.java, col.path, uid) { list ->
            list.sortedBy { it.name }
        })
    }

    fun observeBookings(societyId: String, role: UserRole): Flow<List<FacilityBookingItem>> = flow {
        val uid = requireUserId()
        val col = db.collection("societies").document(societyId).collection("bookings")
        val query = if (role == UserRole.ADMIN) col.whereEqualTo("adminUid", uid) else col.whereEqualTo("userId", uid)
        emitAll(observeQuery(query, FacilityBookingItem::class.java, col.path, uid) { list ->
            list.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        })
    }

    fun observeFamily(uid: String): Flow<List<FamilyMemberItem>> =
        observeQuery(
            db.collection("users").document(uid).collection("family"),
            FamilyMemberItem::class.java,
            "users/$uid/family",
            uid
        ) { list -> list.sortedBy { it.name } }

    fun observeVehicles(uid: String): Flow<List<VehicleItem>> =
        observeQuery(
            db.collection("users").document(uid).collection("vehicles"),
            VehicleItem::class.java,
            "users/$uid/vehicles",
            uid
        ) { list -> list.sortedBy { it.plateNumber } }

    // ---- Maintenance Dues (Admin-only write & payment status update) ----

    suspend fun createDue(
        societyId: String,
        residentUid: String,
        flatCode: String,
        residentName: String,
        monthLabel: String,
        maintenanceBase: Long,
        sinkingFund: Long,
        waterCharge: Long,
        parkingCharge: Long,
        dueDateMillis: Long
    ): Result<Unit> {
        var path = "societies/$societyId/dues"
        return try {
            val uid = requireUserId()
            val cleanFlat = flatCode.trim().uppercase().take(20)
            val cleanName = residentName.trim().take(100)
            val cleanMonth = monthLabel.trim().take(40)
            require(cleanFlat.isNotBlank()) { "Flat number is required." }
            require(cleanName.isNotBlank()) { "Resident name is required." }
            require(cleanMonth.length >= 2) { "Billing month is required." }

            val base = maintenanceBase.coerceIn(0L, 5_000_000L)
            val sinking = sinkingFund.coerceIn(0L, 2_000_000L)
            val water = waterCharge.coerceIn(0L, 1_000_000L)
            val parking = parkingCharge.coerceIn(0L, 1_000_000L)
            val total = base + sinking + water + parking

            val docRef = db.collection("societies").document(societyId).collection("dues").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "societyId" to societyId,
                    "adminUid" to uid,
                    "residentUid" to residentUid.take(128),
                    "flatCode" to cleanFlat,
                    "residentName" to cleanName,
                    "monthLabel" to cleanMonth,
                    "amount" to total,
                    "maintenanceBase" to base,
                    "sinkingFund" to sinking,
                    "waterCharge" to water,
                    "parkingCharge" to parking,
                    "dueDateMillis" to dueDateMillis.coerceAtLeast(1L),
                    "status" to BillStatus.PENDING,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDueStatusByAdmin(
        societyId: String,
        dueId: String,
        newStatus: String,
        receiptRef: String,
        note: String
    ): Result<Unit> {
        var path = "societies/$societyId/dues/$dueId"
        return try {
            requireUserId()
            require(dueId.isNotBlank()) { "Invalid due record." }
            val validStatus = if (newStatus in listOf(BillStatus.PENDING, BillStatus.OVERDUE, BillStatus.PAID)) newStatus else BillStatus.PENDING
            val docRef = db.collection("societies").document(societyId).collection("dues").document(dueId)
            path = docRef.path
            val updateMap = mutableMapOf<String, Any>(
                "status" to validStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (validStatus == BillStatus.PAID) {
                updateMap["paidAtMillis"] = System.currentTimeMillis()
                updateMap["receiptRef"] = receiptRef.trim().ifBlank { Formatters.generateReceiptId() }.take(80)
                updateMap["updatedByNote"] = note.trim().ifBlank { "Marked paid by Society Admin" }.take(200)
            } else {
                updateMap["updatedByNote"] = note.trim().ifBlank { "Updated by Society Admin" }.take(200)
            }
            docRef.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Visitors (QR / PassCode — NO login OTP) ----

    suspend fun createVisitorPass(
        societyId: String,
        adminUid: String,
        residentUid: String,
        name: String,
        phone: String,
        flatCode: String,
        visitorType: String,
        vendorOrCompany: String,
        vehicleNumber: String,
        purpose: String,
        status: String,
        approvedBy: String
    ): Result<VisitorEntry> {
        var path = "societies/$societyId/visitors"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(100)
            val cleanFlat = flatCode.trim().uppercase().take(20)
            require(cleanName.isNotBlank()) { "Visitor name is required." }
            require(cleanFlat.isNotBlank()) { "Flat number is required." }
            val passCode = Formatters.generatePassCode()
            val now = System.currentTimeMillis()

            val docRef = db.collection("societies").document(societyId).collection("visitors").document()
            path = docRef.path
            val payload = mapOf(
                "societyId" to societyId,
                "adminUid" to adminUid,
                "createdByUid" to uid,
                "residentUid" to residentUid.take(128),
                "name" to cleanName,
                "phone" to phone.filter { it.isDigit() }.take(15),
                "flatCode" to cleanFlat,
                "visitorType" to visitorType,
                "vendorOrCompany" to vendorOrCompany.trim().take(80),
                "vehicleNumber" to vehicleNumber.trim().uppercase().take(24).ifBlank { null },
                "purpose" to purpose.trim().take(120).ifBlank { visitorType },
                "passCode" to passCode,
                "status" to status,
                "entryAtMillis" to if (status == VisitorStatus.INSIDE) now else null,
                "approvedBy" to approvedBy.trim().take(100).ifBlank { null },
                "gateName" to "Main Gate 1",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(
                VisitorEntry(
                    id = docRef.id,
                    societyId = societyId,
                    adminUid = adminUid,
                    createdByUid = uid,
                    residentUid = residentUid,
                    name = cleanName,
                    phone = phone.filter { it.isDigit() }.take(15),
                    flatCode = cleanFlat,
                    visitorType = visitorType,
                    vendorOrCompany = vendorOrCompany.trim(),
                    vehicleNumber = vehicleNumber.trim().uppercase().ifBlank { null },
                    purpose = purpose.trim().ifBlank { visitorType },
                    passCode = passCode,
                    status = status,
                    entryAtMillis = if (status == VisitorStatus.INSIDE) now else null,
                    approvedBy = approvedBy.trim().ifBlank { null },
                    gateName = "Main Gate 1"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateVisitorStatus(
        societyId: String,
        visitorId: String,
        newStatus: String,
        approvedBy: String? = null
    ): Result<Unit> {
        var path = "societies/$societyId/visitors/$visitorId"
        return try {
            requireUserId()
            val docRef = db.collection("societies").document(societyId).collection("visitors").document(visitorId)
            path = docRef.path
            val map = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!approvedBy.isNullOrBlank()) map["approvedBy"] = approvedBy.take(100)
            if (newStatus == VisitorStatus.INSIDE) map["entryAtMillis"] = System.currentTimeMillis()
            if (newStatus == VisitorStatus.EXITED) map["exitAtMillis"] = System.currentTimeMillis()
            docRef.update(map).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Complaints ----

    suspend fun raiseComplaint(
        societyId: String,
        adminUid: String,
        flatCode: String,
        raisedBy: String,
        category: String,
        title: String,
        description: String,
        priority: String,
        photoUri: String?
    ): Result<String> {
        var path = "societies/$societyId/complaints"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.length >= 2) { "Please enter an issue summary." }
            val ticketId = Formatters.generateTicketId()
            val docRef = db.collection("societies").document(societyId).collection("complaints").document()
            path = docRef.path
            val payload = mapOf(
                "societyId" to societyId,
                "adminUid" to adminUid,
                "userId" to uid,
                "ticketId" to ticketId,
                "flatCode" to flatCode.trim().uppercase().take(20),
                "raisedBy" to raisedBy.trim().take(100),
                "category" to category.trim().take(40),
                "title" to cleanTitle,
                "description" to description.trim().ifBlank { "Inspection requested." }.take(1000),
                "priority" to priority,
                "status" to ComplaintStatus.SUBMITTED,
                "assignedStaff" to "Unassigned",
                "photoUri" to photoUri?.take(600)?.ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(ticketId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceComplaint(
        societyId: String,
        complaintId: String,
        nextStatus: String,
        assignedStaff: String
    ): Result<Unit> {
        var path = "societies/$societyId/complaints/$complaintId"
        return try {
            requireUserId()
            val docRef = db.collection("societies").document(societyId).collection("complaints").document(complaintId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to nextStatus,
                    "assignedStaff" to assignedStaff.trim().take(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Notices ----

    suspend fun publishNotice(
        societyId: String,
        title: String,
        body: String,
        category: String,
        author: String,
        pinned: Boolean
    ): Result<Unit> {
        var path = "societies/$societyId/notices"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(160)
            val cleanBody = body.trim().take(2000)
            require(cleanTitle.length >= 2 && cleanBody.length >= 2) { "Headline and details are required." }
            val docRef = db.collection("societies").document(societyId).collection("notices").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "societyId" to societyId,
                    "adminUid" to uid,
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "category" to category,
                    "author" to author.trim().take(120),
                    "pinned" to pinned,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(societyId: String, noticeId: String): Result<Unit> {
        val path = "societies/$societyId/notices/$noticeId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Residents & Staff ----

    suspend fun addResident(
        societyId: String,
        flatCode: String,
        wing: String,
        name: String,
        phone: String,
        occupancyType: String,
        membersCount: Int
    ): Result<Unit> {
        var path = "societies/$societyId/residents"
        return try {
            val uid = requireUserId()
            val cleanFlat = flatCode.trim().uppercase().take(20)
            val cleanName = name.trim().take(100)
            require(cleanFlat.isNotBlank() && cleanName.isNotBlank()) { "Flat code and resident name are required." }
            val docRef = db.collection("societies").document(societyId).collection("residents").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "societyId" to societyId,
                    "adminUid" to uid,
                    "flatCode" to cleanFlat,
                    "wing" to wing.trim().uppercase().ifBlank { cleanFlat.take(1) }.take(10),
                    "name" to cleanName,
                    "phone" to phone.filter { it.isDigit() }.take(15),
                    "occupancyType" to if (occupancyType == "TENANT") "TENANT" else "OWNER",
                    "membersCount" to membersCount.coerceIn(1, 30),
                    "vehiclesCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addStaff(
        societyId: String,
        name: String,
        role: String,
        phone: String,
        shift: String
    ): Result<Unit> {
        var path = "societies/$societyId/staff"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(100)
            require(cleanName.isNotBlank()) { "Staff name is required." }
            val docRef = db.collection("societies").document(societyId).collection("staff").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "societyId" to societyId,
                    "adminUid" to uid,
                    "name" to cleanName,
                    "role" to role.trim().ifBlank { "Support" }.take(60),
                    "phone" to phone.filter { it.isDigit() }.take(15),
                    "shift" to shift.trim().ifBlank { "Morning" }.take(80),
                    "onDuty" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStaffDuty(societyId: String, staffId: String, onDuty: Boolean): Result<Unit> {
        val path = "societies/$societyId/staff/$staffId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf("onDuty" to onDuty, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Facilities & Bookings ----

    suspend fun addFacility(
        societyId: String,
        name: String,
        category: String,
        capacity: String,
        openHours: String,
        rules: String,
        feeNote: String
    ): Result<Unit> {
        var path = "societies/$societyId/facilities"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(100)
            require(cleanName.length >= 2) { "Amenity name is required." }
            val docRef = db.collection("societies").document(societyId).collection("facilities").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "societyId" to societyId,
                    "adminUid" to uid,
                    "name" to cleanName,
                    "category" to category.trim().ifBlank { "Events" }.take(40),
                    "capacity" to capacity.trim().ifBlank { "Up to 50 guests" }.take(60),
                    "openHours" to openHours.trim().ifBlank { "6 AM – 10 PM" }.take(60),
                    "rules" to rules.trim().take(400),
                    "feeNote" to feeNote.trim().ifBlank { "Updated by Admin" }.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun requestBooking(
        societyId: String,
        adminUid: String,
        facility: FacilityItem,
        flatCode: String,
        bookedBy: String,
        dateLabel: String,
        timeSlot: String
    ): Result<Unit> {
        var path = "societies/$societyId/bookings"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("societies").document(societyId).collection("bookings").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "societyId" to societyId,
                    "adminUid" to adminUid,
                    "userId" to uid,
                    "facilityId" to facility.id,
                    "facilityName" to facility.name.take(100),
                    "flatCode" to flatCode.trim().uppercase().take(20),
                    "bookedBy" to bookedBy.trim().take(100),
                    "dateLabel" to dateLabel.trim().take(40),
                    "timeSlot" to timeSlot.trim().take(60),
                    "status" to BookingStatus.PENDING,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(societyId: String, bookingId: String, status: String): Result<Unit> {
        val path = "societies/$societyId/bookings/$bookingId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Private Family & Vehicles ----

    suspend fun addFamilyMember(
        flatCode: String,
        name: String,
        relation: String,
        age: Int,
        phone: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(100)
            require(cleanName.isNotBlank()) { "Member name is required." }
            val docRef = db.collection("users").document(uid).collection("family").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "flatCode" to flatCode.trim().uppercase().take(20),
                "name" to cleanName,
                "relation" to relation.trim().ifBlank { "Family" }.take(40),
                "age" to age.coerceIn(0, 130),
                "phone" to phone.filter { it.isDigit() }.take(15).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFamilyMember(memberId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        val path = "users/$uid/family/$memberId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addVehicle(
        flatCode: String,
        type: String,
        model: String,
        plateNumber: String,
        parkingSlot: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanPlate = plateNumber.trim().uppercase().take(24)
            require(cleanPlate.length >= 3) { "Enter a valid number plate." }
            val docRef = db.collection("users").document(uid).collection("vehicles").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "flatCode" to flatCode.trim().uppercase().take(20),
                    "type" to if (type == "Two-Wheeler") "Two-Wheeler" else "Car",
                    "model" to model.trim().ifBlank { type }.take(80),
                    "plateNumber" to cleanPlate,
                    "parkingSlot" to parkingSlot.trim().uppercase().take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVehicle(vehicleId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        val path = "users/$uid/vehicles/$vehicleId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
