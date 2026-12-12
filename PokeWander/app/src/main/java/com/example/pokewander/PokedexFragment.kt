package com.example.pokewander

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class PokedexFragment : Fragment(R.layout.fragment_pokedex) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val header = Header(view.findViewById(R.id.header))
        header.setTitle(getString(R.string.tab_pokedex))
        val recycler = view.findViewById<RecyclerView>(R.id.recyclerPokedex)

        val adapter = PokedexAdapter()
        recycler.layoutManager = GridLayoutManager(requireContext(), 3)
        recycler.setHasFixedSize(true)
        recycler.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.discovered.collect { list ->
                    adapter.submit(list)
                    header.setPill(getString(R.string.pokedex_count, list.size, GameRules.TOTAL_POKEMON))
                }
            }
        }
    }
}
