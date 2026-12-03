package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.databinding.FragmentResultBinding

class ResultFragment : Fragment() {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // čas a rekord, které přišly ze hry
        val timeMs = arguments?.getLong("timeMs") ?: 0L
        val newRecord = arguments?.getBoolean("newRecord") ?: false

        binding.tvTime.text = getString(R.string.result_time, timeMs / 1000.0)

        if (newRecord) {
            binding.tvNewRecord.visibility = View.VISIBLE
        }

        binding.btnAgain.setOnClickListener {
            findNavController().navigate(R.id.action_result_to_game)
        }

        binding.btnMenu.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
