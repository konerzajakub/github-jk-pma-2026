package com.example.myapp013anavigationdemo.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.myapp013anavigationdemo.R
import com.example.myapp013anavigationdemo.databinding.FragmentGreetingBinding

class GreetingFragment : Fragment() {

    private var _binding: FragmentGreetingBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGreetingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // jmeno, ktere prislo z profilu
        val name = arguments?.getString("name") ?: ""
        binding.tvGreeting.text = getString(R.string.greeting_text, name)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
