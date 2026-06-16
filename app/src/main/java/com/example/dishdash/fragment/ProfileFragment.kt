package com.example.dishdash.fragment

import android.R.attr.name
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.dishdash.R
import com.example.dishdash.databinding.FragmentProfileBinding
import com.example.dishdash.databinding.FragmentSearchBinding
import com.example.dishdash.model.UserModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentProfileBinding.inflate(inflater,container,false)

        setUserData()

        binding.saveInformationBtn.setOnClickListener {
            val names = binding.name.text.toString()
            val addresses = binding.address.text.toString()
            val emails = binding.email.text.toString()
            val phones = binding.phone.text.toString()

            updateUserData(names,addresses,emails,phones)
        }
        return binding.root
    }

    private fun setUserData(){
        val userId: String?= auth.currentUser?.uid

        if(userId!=null){
            val userReference = database.getReference("user").child(userId)
            userReference.addListenerForSingleValueEvent(
                object : com.google.firebase.database.ValueEventListener {
                    override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                        if(snapshot.exists()){

                            //Setting data entered by user from database.
                            val userProfile = snapshot.getValue(UserModel::class.java)
                            if (userProfile!=null){
                                binding.name.setText(userProfile.names)
                                binding.address.setText(userProfile.addresses)
                                binding.email.setText(userProfile.emails)
                                binding.phone.setText(userProfile.phones)
                            }

                        }
                    }

                    override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                        Toast.makeText(requireContext() , "Failed to load user data",Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

    }

    private fun updateUserData(name: String, address: String, email: String, phone: String) {
        val userId:String?= auth.currentUser?.uid
        if (userId!=null){
            val userReference: DatabaseReference = database.getReference("user").child(userId)
            val userData = hashMapOf(
                "name" to name,
                "address" to address,
                "email" to email,
                "phone" to phone
            )
            userReference.setValue(userData).addOnSuccessListener {
                Toast.makeText(requireContext() , "Profile Updated Successfully",Toast.LENGTH_SHORT).show()
            }
                .addOnFailureListener{
                    Toast.makeText(requireContext() , "Profile Updation Failed",Toast.LENGTH_SHORT).show()
                }
        }
    }

}