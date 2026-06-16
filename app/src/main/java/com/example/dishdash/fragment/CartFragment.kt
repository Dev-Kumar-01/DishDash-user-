package com.example.dishdash.fragment

import android.R.attr.description
import android.R.attr.name
import android.content.Intent
import android.content.LocusId
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dishdash.CongratsBottomSheet
import com.example.dishdash.PayOutActivity
import com.example.dishdash.R
import com.example.dishdash.adapter.CartAdapter
import com.example.dishdash.databinding.FragmentCartBinding
import com.example.dishdash.model.CartItems
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class CartFragment : Fragment() {
    private lateinit var binding: FragmentCartBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var foodName: MutableList<String>
    private lateinit var foodPrice: MutableList<String>
    private lateinit var foodImageUrl: MutableList<String>
    private lateinit var foodDescription: MutableList<String>
    private lateinit var foodIngredients: MutableList<String>
    private lateinit var quantity: MutableList<Int>
    private lateinit var cartAdapter: CartAdapter
    private lateinit var userId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCartBinding.inflate(inflater, container, false)

        auth = FirebaseAuth.getInstance()

        retrieveCartItems()

        binding.proceedButton.setOnClickListener {
            //For getting the ordered item details
            getOrderedItemsDetail()
        }
        return binding.root
    }

    fun getOrderedItemsDetail() {
        val orderIdReference = database.reference.child("user").child(userId).child("CartItems")
        val foodName = mutableListOf<String>()
        val foodPrice = mutableListOf<String>()
        val foodDescription = mutableListOf<String>()
        val foodImage = mutableListOf<String>()
        val foodIngredients = mutableListOf<String>()
        val foodQuantity = cartAdapter.getUpdatedItemQuantities()

        orderIdReference.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (foodSnapshot in snapshot.children) {
                    //Get cart items to respective list
                    val orderItems = foodSnapshot.getValue(CartItems::class.java)
                    //Add item details into list
                    orderItems?.foodName?.let {
                        foodName.add(it)
                    }
                    orderItems?.foodPrice?.let {
                        foodPrice.add(it)
                    }
                    orderItems?.foodDescription?.let {
                        foodDescription.add(it)
                    }
                    orderItems?.foodImage?.let {
                        foodImage.add(it)
                    }
                    orderItems?.foodIngredient?.let {
                        foodIngredients.add(it)
                    }
                }

                orderNow(
                    foodName,
                    foodPrice,
                    foodDescription,
                    foodImage,
                    foodIngredients,
                    foodQuantity
                )

            }


            override fun onCancelled(error: DatabaseError) {

            }
        })

    }

    private fun orderNow(
        foodName: MutableList<String>,
        foodPrice: MutableList<String>,
        foodDescription: MutableList<String>,
        foodImage: MutableList<String>,
        foodIngredients: MutableList<String>,
        foodQuantity: MutableList<Int>
    ) {
        if (isAdded && context != null) {
            val intent = Intent(requireContext(), PayOutActivity::class.java)
            intent.putExtra("FoodItemName", foodName as ArrayList<String>)
            intent.putExtra("FoodItemPrice", foodPrice as ArrayList<String>)
            intent.putExtra("FoodItemDescription", foodDescription as ArrayList<String>)
            intent.putExtra("FoodItemImage", foodImage as ArrayList<String>)
            intent.putExtra("FoodItemIngredients", foodIngredients as ArrayList<String>)
            intent.putExtra("FoodItemQuantity", foodQuantity as ArrayList<Int>)
            startActivity(intent)
        }
    }

    private fun retrieveCartItems() {
        //Database reference
        database = FirebaseDatabase.getInstance()

        userId = auth.currentUser?.uid ?: ""

        val foodRef = database.reference.child("user").child(userId).child("CartItems")
        foodName = mutableListOf()
        foodPrice = mutableListOf()
        foodDescription = mutableListOf()
        foodIngredients = mutableListOf()
        foodImageUrl = mutableListOf()
        quantity = mutableListOf()

        //Fetch data from database
        foodRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                for (foodSnapshot in snapshot.children) {
                    val cartItems = foodSnapshot.getValue(CartItems::class.java)

                    cartItems?.foodName?.let {
                        foodName.add(it)
                    }
                    cartItems?.foodPrice?.let {
                        foodPrice.add(it)
                    }
                    cartItems?.foodDescription?.let {
                        foodDescription.add(it)
                    }
                    cartItems?.foodImage?.let {
                        foodImageUrl.add(it)
                    }
                    cartItems?.foodQuantity?.let {
                        quantity.add(it)
                    }
                    cartItems?.foodIngredient?.let {
                        foodIngredients.add(it)
                    }
                }
                setAdapter()
            }


            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                Toast.makeText(context, "Data not fetched", Toast.LENGTH_SHORT).show()
            }

        })

    }

    private fun setAdapter() {
        cartAdapter = CartAdapter(
            requireContext(),
            foodName,
            foodPrice,
            foodImageUrl,
            foodDescription,
            foodIngredients,
            quantity
        )
        binding.cartRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.cartRecyclerView.adapter = cartAdapter
    }

    companion object {
    }
}