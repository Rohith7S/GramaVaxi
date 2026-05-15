package com.gramavaxi.ui.calendar

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.gramavaxi.data.model.Animal
import com.gramavaxi.data.repository.AnimalRepository

class VaccineCalendarViewModel(repository: AnimalRepository) : ViewModel() {
    val animals: LiveData<List<Animal>> = repository.animals.asLiveData()
}
