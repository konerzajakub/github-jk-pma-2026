package com.example.pokewander

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pokewander.data.PokemonRepository
import com.example.pokewander.databinding.FragmentCaughtBinding
import kotlinx.coroutines.launch

class CaughtFragment : Fragment() {

    private var _binding: FragmentCaughtBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCaughtBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.textHeaderTitle.text = getString(R.string.tab_caught)

        val repository = PokemonRepository(requireContext())

        // Click on a Pokémon opens its detail
        val adapter = CaughtAdapter { item ->
            val intent = Intent(requireContext(), DetailActivity::class.java)
            intent.putExtra("caught_id", item.caught.id)
            startActivity(intent)
        }
        binding.recyclerCaught.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCaught.adapter = adapter

        // Flow from Room: the list refreshes itself after catching, renaming or releasing
        viewLifecycleOwner.lifecycleScope.launch {
            repository.caught.collect { list ->
                adapter.submitList(list)
                binding.header.textHeaderPill.text =
                    getString(R.string.caught_count, list.size, GameRules.INVENTORY_CAPACITY)
                if (list.isEmpty()) {
                    binding.textEmpty.visibility = View.VISIBLE
                } else {
                    binding.textEmpty.visibility = View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
