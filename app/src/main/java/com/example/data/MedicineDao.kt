package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    // Profiles
    @Query("SELECT * FROM profiles ORDER BY name ASC")
    fun getAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileById(id: Int): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE isCurrentUser = 1 LIMIT 1")
    fun getCurrentProfileFlow(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Delete
    suspend fun deleteProfile(profile: ProfileEntity)

    @Query("UPDATE profiles SET isCurrentUser = 0")
    suspend fun clearCurrentUserFlag()

    @Query("UPDATE profiles SET isCurrentUser = 1 WHERE id = :id")
    suspend fun setCurrentUser(id: Int)

    // Medicines
    @Query("SELECT * FROM medicines WHERE profileId = :profileId ORDER BY name ASC")
    fun getMedicinesByProfile(profileId: Int): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines WHERE profileId = :profileId ORDER BY name ASC")
    suspend fun getMedicinesByProfileSync(profileId: Int): List<MedicineEntity>

    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getMedicineById(id: Int): MedicineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: MedicineEntity): Long

    @Update
    suspend fun updateMedicine(medicine: MedicineEntity)

    @Delete
    suspend fun deleteMedicine(medicine: MedicineEntity)

    // Dose Records
    @Query("SELECT * FROM dose_records WHERE profileId = :profileId ORDER BY expectedTime DESC")
    fun getDoseRecordsByProfile(profileId: Int): Flow<List<DoseRecordEntity>>

    @Query("SELECT * FROM dose_records WHERE profileId = :profileId ORDER BY expectedTime DESC")
    suspend fun getDoseRecordsByProfileSync(profileId: Int): List<DoseRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoseRecord(record: DoseRecordEntity): Long

    @Update
    suspend fun updateDoseRecord(record: DoseRecordEntity)

    @Delete
    suspend fun deleteDoseRecord(record: DoseRecordEntity)

    @Query("DELETE FROM dose_records WHERE medicineId = :medicineId")
    suspend fun deleteDoseRecordsForMedicine(medicineId: Int)
}
