package com.example.dishdash.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dishdash.R
import com.example.dishdash.adapter.MenuAdapter
import com.example.dishdash.databinding.FragmentSearchBinding

class SearchFragment : Fragment() {

    private lateinit var binding: FragmentSearchBinding

    private lateinit var adapter: MenuAdapter

    private val originalMenuFoodName =
        listOf("Burger", "Noodles", "Sandwich", "Momos", "Pizza", "Soup", "Ramen")
    private val originalMenuItemPrice = listOf("$4", "$6", "$3", "$5", "$7", "$2", "$9")
    private val originalMenuImage = listOf(
        R.drawable.menu1img,
        R.drawable.menu2img,
        R.drawable.menu3img,
        R.drawable.menu1img,
        R.drawable.menu2img,
        R.drawable.menu3img,
        R.drawable.menu1img
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    private val filterMenuFoodName = mutableListOf<String>()
    private val filterMenuItemPrice = mutableListOf<String>()
    private val filterMenuFoodImage = mutableListOf<Int>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentSearchBinding.inflate(inflater, container, false)

//        adapter = MenuAdapter(
//            filterMenuFoodName,
//            filterMenuItemPrice,
//            filterMenuFoodImage,
//            requireContext()
//        )
        binding.menuRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.menuRecyclerView.adapter = adapter

        //setup searchview kaa yha se hooga
        setupSearchView()

        //saare menu items show hoonge
        showAllMenu()

        return binding.root
    }

    private fun showAllMenu() {

        filterMenuFoodName.clear()
        filterMenuItemPrice.clear()
        filterMenuFoodImage.clear()

        filterMenuFoodName.addAll(originalMenuFoodName)
        filterMenuItemPrice.addAll(originalMenuItemPrice)
        filterMenuFoodImage.addAll(originalMenuImage)

        adapter.notifyDataSetChanged()

    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object :
            android.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                filterMenuItem(query)
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                filterMenuItem(newText)
                return true
            }
        }
        )
    }

    private fun filterMenuItem(query: String) {
        filterMenuFoodName.clear()
        filterMenuItemPrice.clear()
        filterMenuFoodImage.clear()

        originalMenuFoodName.forEachIndexed { index, foodName ->
            if (foodName.contains(query, ignoreCase = true)) {
                filterMenuFoodName.add(foodName)
                filterMenuItemPrice.add(originalMenuItemPrice[index])
                filterMenuFoodImage.add(originalMenuImage[index])
            }
        }

        adapter.notifyDataSetChanged()

    }

    companion object {

    }
}
