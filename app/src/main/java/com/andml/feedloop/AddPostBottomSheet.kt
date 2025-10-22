package com.andml.feedloop

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.andml.feedloop.databinding.BottomSheetAddPostBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.database

class AddPostBottomSheet : BottomSheetDialogFragment(){

    private var _binding: BottomSheetAddPostBinding?=null
    private val binding get()= _binding!!

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding= BottomSheetAddPostBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database= Firebase.database("https://feedloop-f5658-default-rtdb.europe-west1.firebasedatabase.app").reference.child("posts")
        auth= Firebase.auth

        binding.submitPostButton.setOnClickListener {
            submitPost()
        }
    }

    private fun submitPost()
    {
        val postText=binding.postEditText.text.toString().trim()

        if (postText.isEmpty())
        {
            binding.postTextInputLayout.error="Feedback cannot be empty"
        }
        else
        {
            binding.postTextInputLayout.error=null
        }
        val userId=auth.currentUser?.uid
        if(userId==null)
        {
            Toast.makeText(context,"Error", Toast.LENGTH_SHORT).show()
            return
        }
        val post = Post(text = postText, uid = userId, timestamp = System.currentTimeMillis())

        database.push().setValue(post)
            .addOnSuccessListener {
                // Success!
                Log.d(TAG, "Post submitted successfully")
                Toast.makeText(context, "Feedback submitted!", Toast.LENGTH_SHORT).show()
                dismiss()
            }
            .addOnFailureListener { e ->
                // Failed
                Log.w(TAG, "Error submitting post", e)
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding=null
    }
    companion object{
        const val TAG="AddPostBottomSheet"
    }
}