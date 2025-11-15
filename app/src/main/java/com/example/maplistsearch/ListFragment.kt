package com.example.maplistsearch

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.maplistsearch.databinding.FragmentListBottomsheetBinding

class ListFragment : Fragment() {

    private var _binding: FragmentListBottomsheetBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: SharedViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentListBottomsheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        vm = ViewModelProvider(requireActivity()).get(SharedViewModel::class.java)

        // The new adapter only needs the click listener.
        val adapter = PlaceAdapter { place ->
            vm.selectPlace(place) // Use the correct ViewModel method.
        }

        binding.placesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.placesRecyclerView.adapter = adapter

        // Observe the correct LiveData from the ViewModel.
        vm.filteredPlaces.observe(viewLifecycleOwner) { places ->
            // The ListAdapter will handle the updates efficiently.
            adapter.submitList(places)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
