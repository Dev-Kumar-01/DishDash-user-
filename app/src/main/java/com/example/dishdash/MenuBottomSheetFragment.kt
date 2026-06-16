package com.example.dishdash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dishdash.adapter.MenuAdapter
import com.example.dishdash.databinding.FragmentMenuBottomSheetBinding
import com.example.dishdash.model.MenuItems
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MenuBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentMenuBottomSheetBinding
    private lateinit var menuItem: MutableList<MenuItems>
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentMenuBottomSheetBinding.inflate(inflater, container, false)

        binding.buttonBackMenu.setOnClickListener {
            dismiss()
        }

        retrieveMenuItems()


        return binding.root
    }

    //Foe getting the adapter data about the items
    private fun retrieveMenuItems() {
        database = FirebaseDatabase.getInstance()
        val foodRef = database.reference.child("menu")
        menuItem = mutableListOf()

        foodRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                menuItem.clear()
                for (foodSnapshot in snapshot.children) {
                    val food = foodSnapshot.getValue(MenuItems::class.java)
                    food?.let { menuItem.add(it) }
                }
                setAdapter()
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                // Handle error if needed

            }
        })

    }

    private fun setAdapter() {
        val adapter = MenuAdapter(menuItem, requireContext())
        binding.menuRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.menuRecyclerView.adapter = adapter
    }

}
