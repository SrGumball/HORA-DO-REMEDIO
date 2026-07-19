package com.example.data

import kotlinx.coroutines.flow.Flow

class MedicineRepository(private val medicineDao: MedicineDao) {
    val allProfiles: Flow<List<ProfileEntity>> = medicineDao.getAllProfiles()
    val currentProfile: Flow<ProfileEntity?> = medicineDao.getCurrentProfileFlow()

    suspend fun getCurrentProfileSync(): ProfileEntity? = medicineDao.getCurrentProfile()

    suspend fun insertProfile(profile: ProfileEntity): Long = medicineDao.insertProfile(profile)
    suspend fun updateProfile(profile: ProfileEntity) = medicineDao.updateProfile(profile)
    suspend fun deleteProfile(profile: ProfileEntity) = medicineDao.deleteProfile(profile)
    
    suspend fun switchProfile(profileId: Int) {
        medicineDao.clearCurrentUserFlag()
        medicineDao.setCurrentUser(profileId)
    }

    fun getMedicinesByProfile(profileId: Int): Flow<List<MedicineEntity>> = medicineDao.getMedicinesByProfile(profileId)
    suspend fun getMedicinesByProfileSync(profileId: Int): List<MedicineEntity> = medicineDao.getMedicinesByProfileSync(profileId)
    
    suspend fun getMedicineById(id: Int): MedicineEntity? = medicineDao.getMedicineById(id)
    suspend fun insertMedicine(medicine: MedicineEntity): Long = medicineDao.insertMedicine(medicine)
    suspend fun updateMedicine(medicine: MedicineEntity) = medicineDao.updateMedicine(medicine)
    suspend fun deleteMedicine(medicine: MedicineEntity) {
        medicineDao.deleteDoseRecordsForMedicine(medicine.id)
        medicineDao.deleteMedicine(medicine)
    }

    fun getDoseRecordsByProfile(profileId: Int): Flow<List<DoseRecordEntity>> = medicineDao.getDoseRecordsByProfile(profileId)
    suspend fun getDoseRecordsByProfileSync(profileId: Int): List<DoseRecordEntity> = medicineDao.getDoseRecordsByProfileSync(profileId)
    suspend fun insertDoseRecord(record: DoseRecordEntity): Long = medicineDao.insertDoseRecord(record)
    suspend fun updateDoseRecord(record: DoseRecordEntity) = medicineDao.updateDoseRecord(record)
    suspend fun deleteDoseRecord(record: DoseRecordEntity) = medicineDao.deleteDoseRecord(record)
}
