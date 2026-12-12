package com.example.pokewander

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.pokewander.data.PokemonRepository
import com.example.pokewander.databinding.FragmentPokedexBinding
import kotlinx.coroutines.launch

class PokedexFragment : Fragment() {

    private var _binding: FragmentPokedexBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPokedexBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.textHeaderTitle.text = getString(R.string.tab_pokedex)

        val repository = PokemonRepository(requireContext())

        val adapter = PokedexAdapter()
        // three Pokémon in a row
        binding.recyclerPokedex.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.recyclerPokedex.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repository.discovered.collect { list ->
                adapter.submitList(list)
                binding.header.textHeaderPill.text =
                    getString(R.string.pokedex_count, list.size, GameRules.TOTAL_POKEMON)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
