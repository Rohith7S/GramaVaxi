package com.gramavaxi.ui.ledger

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.gramavaxi.data.model.Animal
import com.gramavaxi.data.repository.AnimalRepository
import kotlinx.coroutines.launch

class AnimalLedgerViewModel(private val repository: AnimalRepository) : ViewModel() {
    val animals: LiveData<List<Animal>> = repository.animals.asLiveData()
    private val _savedAnimal = MutableLiveData<Animal?>()
    val savedAnimal: LiveData<Animal?> = _savedAnimal

    fun addAnimal(animal: Animal) {
        viewModelScope.launch {
            val id = repository.addAnimal(animal)
            _savedAnimal.value = animal.copy(id = id.toInt())
        }
    }

    fun clearSavedAnimal() {
        _savedAnimal.value = null
    }
}
