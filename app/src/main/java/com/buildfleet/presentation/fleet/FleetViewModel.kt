package com.buildfleet.presentation.fleet

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.repository.EquipmentRepository
import com.buildfleet.data.repository.SeedData
import com.buildfleet.domain.model.Validators
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class VehicleFormState(
    val editingId: String? = null,
    val step: Int = 1,
    val category: EquipmentCategory = EquipmentCategory.JCB,
    val brand: String = "",
    val model: String = "",
    val name: String = "",
    val year: String = "2024",
    val registrationNumber: String = "",
    val location: String = "Sriperumbudur",
    val operatingWeight: String = "",
    val bucketCapacity: String = "",
    val dailyRate: String = "",
    val operatorAvailable: Boolean = true,
    val description: String = "",
    val photoLabels: List<String> = listOf("Front Three-Quarter View"),
    val errorMessage: String? = null,
    val savedSuccess: Boolean = false
)

@HiltViewModel
class FleetViewModel @Inject constructor(
    private val equipmentRepository: EquipmentRepository
) : ViewModel() {

    val ownerFleet: StateFlow<List<Equipment>> = equipmentRepository.observeEquipment()
        .map { list -> list.filter { it.ownerId == SeedData.DEMO_OWNER_ID } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _formState = MutableStateFlow(VehicleFormState())
    val formState: StateFlow<VehicleFormState> = _formState.asStateFlow()

    fun resetForm() {
        _formState.value = VehicleFormState()
    }

    fun loadForEdit(equipmentId: String) {
        viewModelScope.launch {
            val eq = equipmentRepository.getById(equipmentId) ?: return@launch
            _formState.value = VehicleFormState(
                editingId = eq.id,
                category = eq.category,
                brand = eq.brand,
                model = eq.model,
                name = eq.name,
                year = eq.manufacturingYear.toString(),
                registrationNumber = eq.registrationNumber,
                location = eq.location,
                operatingWeight = eq.operatingWeight,
                bucketCapacity = eq.bucketCapacity,
                dailyRate = eq.dailyRateInr.toString(),
                operatorAvailable = eq.operatorAvailable,
                description = eq.description,
                photoLabels = eq.imageKeys.ifEmpty { listOf("Main Photo") }
            )
        }
    }

    fun updateCategory(c: EquipmentCategory) = _formState.update { it.copy(category = c, errorMessage = null) }
    fun updateBrand(v: String) = _formState.update { it.copy(brand = v, errorMessage = null) }
    fun updateModel(v: String) = _formState.update { it.copy(model = v, errorMessage = null) }
    fun updateName(v: String) = _formState.update { it.copy(name = v, errorMessage = null) }
    fun updateYear(v: String) = _formState.update { it.copy(year = v.filter { c -> c.isDigit() }.take(4), errorMessage = null) }
    fun updateRegNumber(v: String) = _formState.update { it.copy(registrationNumber = v.uppercase(), errorMessage = null) }
    fun updateLocation(v: String) = _formState.update { it.copy(location = v, errorMessage = null) }
    fun updateOperatingWeight(v: String) = _formState.update { it.copy(operatingWeight = v, errorMessage = null) }
    fun updateBucketCapacity(v: String) = _formState.update { it.copy(bucketCapacity = v, errorMessage = null) }
    fun updateDailyRate(v: String) = _formState.update { it.copy(dailyRate = v.filter { c -> c.isDigit() }, errorMessage = null) }
    fun toggleOperator(v: Boolean) = _formState.update { it.copy(operatorAvailable = v) }
    fun updateDescription(v: String) = _formState.update { it.copy(description = v) }

    fun addDemoPhoto() {
        _formState.update { s ->
            if (s.photoLabels.size >= 5) s
            else s.copy(photoLabels = s.photoLabels + "Site Photo ${s.photoLabels.size + 1}")
        }
    }

    fun removePhotoAt(index: Int) {
        _formState.update { s ->
            if (s.photoLabels.size <= 1) s
            else s.copy(photoLabels = s.photoLabels.filterIndexed { i, _ -> i != index })
        }
    }

    fun nextFormStep() {
        val s = _formState.value
        val err = when (s.step) {
            1 -> Validators.validateVehicleSpec(s.brand, "Brand")
                ?: Validators.validateVehicleSpec(s.model, "Model")
                ?: Validators.validateVehicleSpec(s.name, "Vehicle name")
                ?: Validators.validateRegistrationNumber(s.registrationNumber)
                ?: Validators.validateLocation(s.location)
            2 -> Validators.validateVehicleSpec(s.operatingWeight, "Operating weight")
                ?: Validators.validateVehicleSpec(s.bucketCapacity, "Bucket / load capacity")
                ?: Validators.validateDailyRate(s.dailyRate)
            else -> null
        }
        if (err != null) {
            _formState.update { it.copy(errorMessage = err) }
            return
        }
        _formState.update { it.copy(step = (it.step + 1).coerceAtMost(3), errorMessage = null) }
    }

    fun previousFormStep() {
        _formState.update { it.copy(step = (it.step - 1).coerceAtLeast(1), errorMessage = null) }
    }

    fun publishVehicle() {
        val s = _formState.value
        val rate = s.dailyRate.toIntOrNull() ?: 4500
        val imageKey = when (s.category) {
            EquipmentCategory.JCB -> "jcb"
            EquipmentCategory.EXCAVATOR -> "excavator"
            EquipmentCategory.TIPPER_TRUCK -> "tipper"
            EquipmentCategory.CRANE -> "crane"
            EquipmentCategory.BULLDOZER -> "bulldozer"
            EquipmentCategory.LORRY -> "lorry"
            EquipmentCategory.TRACTOR -> "tractor"
            EquipmentCategory.ROAD_ROLLER -> "road_roller"
        }
        val equipment = Equipment(
            id = s.editingId ?: "EQ-${(200..999).random()}",
            ownerId = SeedData.DEMO_OWNER_ID,
            ownerName = SeedData.demoOwner.fullName,
            ownerVerified = true,
            name = s.name.trim(),
            brand = s.brand.trim(),
            model = s.model.trim(),
            category = s.category,
            manufacturingYear = s.year.toIntOrNull() ?: 2024,
            registrationNumber = s.registrationNumber.trim().uppercase(),
            location = s.location,
            distanceKm = 5.0,
            dailyRateInr = rate,
            operatingWeight = s.operatingWeight.trim(),
            bucketCapacity = s.bucketCapacity.trim(),
            operatorAvailable = s.operatorAvailable,
            operatorChargePerDayInr = if (s.operatorAvailable) 900 else 0,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.8,
            reviewCount = 1,
            description = s.description.ifBlank { "Newly listed ${s.category.displayName} maintained by ${SeedData.demoOwner.fullName}." },
            conditions = listOf("Fuel excluded", "8-hour standard shift", "Verified BuildFleet listing"),
            imageKeys = List(s.photoLabels.size.coerceIn(1, 5)) { imageKey },
            recommendedScore = 88
        )
        viewModelScope.launch {
            equipmentRepository.addOrUpdateEquipment(equipment)
            _formState.update { it.copy(savedSuccess = true) }
        }
    }

    fun updateAvailability(id: String, availability: EquipmentAvailability) {
        viewModelScope.launch {
            equipmentRepository.updateAvailability(id, availability)
        }
    }

    fun deleteVehicle(id: String) {
        viewModelScope.launch {
            equipmentRepository.deleteEquipment(id)
        }
    }
}
