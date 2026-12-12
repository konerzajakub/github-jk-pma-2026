package com.example.pokewander

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class CaughtFragment : Fragment(R.layout.fragment_caught) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val header = Header(view.findViewById(R.id.header))
        header.setTitle(getString(R.string.tab_caught))
        val textEmpty = view.findViewById<TextView>(R.id.textEmpty)
        val recycler = view.findViewById<RecyclerView>(R.id.recyclerCaught)

        val adapter = CaughtAdapter { item ->
            startActivity(
                Intent(requireContext(), DetailActivity::class.java)
                    .putExtra(DetailActivity.EXTRA_CAUGHT_ID, item.caught.id)
            )
        }
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.caught.collect { list ->
                    adapter.submitList(list)
                    header.setPill(getString(R.string.caught_count, list.size, GameRules.INVENTORY_CAPACITY))
                    textEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
