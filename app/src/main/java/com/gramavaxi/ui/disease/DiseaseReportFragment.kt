package com.gramavaxi.ui.disease

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.gramavaxi.R
import com.gramavaxi.data.model.Animal
import com.gramavaxi.databinding.FragmentDiseaseReportBinding
import com.gramavaxi.ui.AppViewModelFactory

class DiseaseReportFragment : Fragment() {
    private var _binding: FragmentDiseaseReportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DiseaseReportViewModel by viewModels {
        AppViewModelFactory.from(requireContext())
    }
    private var animals: List<Animal> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDiseaseReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.animals.observe(viewLifecycleOwner) { list ->
            animals = list
            binding.animalSpinner.adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                list.map { it.name }
            )
        }
        binding.submitReportButton.setOnClickListener { submitReport() }
        viewModel.reportSubmitted.observe(viewLifecycleOwner) { submitted ->
            if (!submitted) return@observe
            Toast.makeText(requireContext(), R.string.report_sent, Toast.LENGTH_LONG).show()
            clearForm()
            viewModel.clearSubmitted()
        }
    }

    private fun submitReport() {
        if (animals.isEmpty()) {
            Toast.makeText(requireContext(), R.string.no_animals_for_report, Toast.LENGTH_SHORT).show()
            return
        }
        val symptoms = symptomBoxes().filter { it.isChecked }.map { it.text.toString() }
        if (symptoms.isEmpty()) {
            Toast.makeText(requireContext(), R.string.choose_symptom, Toast.LENGTH_SHORT).show()
            return
        }
        val selectedAnimal = animals[binding.animalSpinner.selectedItemPosition]
        viewModel.submitReport(
            selectedAnimal.id,
            symptoms,
            binding.notesInput.text.toString().trim()
        )
    }

    private fun clearForm() {
        symptomBoxes().forEach { it.isChecked = false }
        binding.notesInput.text?.clear()
    }

    private fun symptomBoxes(): List<CheckBox> = listOf(
        binding.feverCheck,
        binding.notEatingCheck,
        binding.limpingCheck,
        binding.diarrheaCheck,
        binding.woundCheck,
        binding.swellingCheck
    )

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
