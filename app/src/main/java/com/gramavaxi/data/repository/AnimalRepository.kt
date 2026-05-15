package com.gramavaxi.data.repository

import com.gramavaxi.data.db.AnimalDao
import com.gramavaxi.data.db.DiseaseReportDao
import com.gramavaxi.data.db.VaccineDao
import com.gramavaxi.data.model.Animal
import com.gramavaxi.data.model.DiseaseReport
import com.gramavaxi.data.model.VaccineRecord
import kotlinx.coroutines.flow.Flow

class AnimalRepository(
    private val farmerId: Int,
    private val animalDao: AnimalDao,
    private val vaccineDao: VaccineDao,
    private val diseaseReportDao: DiseaseReportDao
) {
    val animals: Flow<List<Animal>> = animalDao.observeAnimals(farmerId)
    val vaccineRecords: Flow<List<VaccineRecord>> = vaccineDao.observeRecords()
    val diseaseReports: Flow<List<DiseaseReport>> = diseaseReportDao.observeReports()

    suspend fun addAnimal(animal: Animal): Long {
        val animalId = animalDao.insert(animal)
        vaccineDao.insert(
            VaccineRecord(
                animalId = animalId.toInt(),
                vaccineName = "Routine livestock vaccine",
                dateGiven = animal.lastVaccinationDate,
                nextDueDate = animal.nextShotDate,
                campLocation = "Temple Square"
            )
        )
        return animalId
    }

    suspend fun reportDisease(animalId: Int, symptoms: List<String>, notes: String) {
        diseaseReportDao.insert(
            DiseaseReport(
                animalId = animalId,
                symptoms = symptoms.joinToString(", "),
                notes = notes
            )
        )
        animalDao.updateSickStatus(animalId, true)
    }
}
