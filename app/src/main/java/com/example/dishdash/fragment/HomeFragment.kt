package com.example.dishdash.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.interfaces.ItemClickListener
import com.denzcoskun.imageslider.models.SlideModel
import com.example.dishdash.MenuBottomSheetFragment
import com.example.dishdash.R
import com.example.dishdash.adapter.MenuAdapter
import com.example.dishdash.adapter.PopularAdapter
import com.example.dishdash.databinding.FragmentHomeBinding
import com.example.dishdash.model.MenuItems
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.snapshot.Index


class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var database: FirebaseDatabase
    private lateinit var menuItem: MutableList<MenuItems>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentHomeBinding.inflate(inflater,container,false)

        //view menu prr click krne se menu page khulega uske liye ye code h bootomsheet(niceh se khulega)
        binding.viewAllMenu.setOnClickListener {
            val bottomSheetDialog = MenuBottomSheetFragment()
            bottomSheetDialog.show(parentFragmentManager,"Test")
        }

        //For popular items(For initially we randomly chose the popular dishes)
        retrieveAndDisplayPopularItems()

        return binding.root

    }

    private fun retrieveAndDisplayPopularItems() {
        //Get reference to the Firebase Realtime Database
        database = FirebaseDatabase.getInstance()
        val foodRef: DatabaseReference = database.reference.child("menu")
        menuItem = mutableListOf()

        //retrieve data from database
        foodRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                menuItem.clear()
                for (foodSnapshot in snapshot.children) {
                    val food = foodSnapshot.getValue(MenuItems::class.java)
                    food?.let { menuItem.add(it) }
                }
                //Set the adapter for the popular items RecyclerView
                randomPopularItems()
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error if needed
            }
        })

    }

    private fun randomPopularItems() {
        //Randomly select 4 items from the menuItem list
        val index = menuItem.indices.toList().shuffled()
        val numItemtoShow = 4
        val subsetMenuItem = index.take(numItemtoShow).map {
            menuItem[it]
        }

        setPopularItemsAdapter(subsetMenuItem)
    }

    private fun setPopularItemsAdapter(subsetMenuItem: List<MenuItems>) {
        val adapter = MenuAdapter(subsetMenuItem, requireContext())
        binding.PopularrecyclerView.layoutManager=LinearLayoutManager(requireContext())
        binding.PopularrecyclerView.adapter = adapter
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val imageList = ArrayList<SlideModel>()
        imageList.add(SlideModel(R.drawable.banner1,ScaleTypes.FIT))
        imageList.add(SlideModel(R.drawable.banner2,ScaleTypes.FIT))
        imageList.add(SlideModel(R.drawable.banner3,ScaleTypes.FIT))

        val imageSlider = binding.imageSlider
        imageSlider.setImageList(imageList)
        imageSlider.setImageList(imageList,ScaleTypes.FIT)
        imageSlider.setItemClickListener(object : ItemClickListener{
            override fun doubleClick(position: Int) {
                TODO("Not yet implemented")
            }

            override fun onItemSelected(position: Int) {
                val itemPosition = imageList[position]
                val itemMessage = "Selected Image $position"
                Toast.makeText(requireContext(), itemMessage,Toast.LENGTH_SHORT).show()
            }
        })
    }



}