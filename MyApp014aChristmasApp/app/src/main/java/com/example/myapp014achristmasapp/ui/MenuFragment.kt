package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myapp014achristmasapp.BEST_TIME_KEY
import com.example.myapp014achristmasapp.CARP_COUNT_KEY
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.databinding.FragmentMenuBinding
import com.example.myapp014achristmasapp.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Načteme uložené statistiky z DataStore
        viewLifecycleOwner.lifecycleScope.launch {
            val preferences = requireContext().dataStore.data.first()
            val bestTime = preferences[BEST_TIME_KEY]
            val carpCount = preferences[CARP_COUNT_KEY] ?: 0

            if (bestTime == null) {
                binding.tvBestTime.text = getString(R.string.best_time_none)
            } else {
                binding.tvBestTime.text = getString(R.string.best_time, bestTime / 1000.0)
            }
            binding.tvCarpCount.text = getString(R.string.carp_count, carpCount)
        }

        binding.btnPlay.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_game)
        }

        binding.btnAbout.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_about)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
