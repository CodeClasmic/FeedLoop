package com.andml.feedloop // <-- Make sure this matches your package name

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.andml.feedloop.databinding.FragmentFeedListBinding
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database


class FeedListFragment : Fragment() {

    private var _binding: FragmentFeedListBinding? = null
    private val binding get() = _binding!!

    // Firebase
    private lateinit var database: DatabaseReference
    private lateinit var postListener: ValueEventListener

    // RecyclerView
    private lateinit var postAdapter: PostAdapter
    private val allPostsList = mutableListOf<Post>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Initialize Firebase (MUST use your URL)
        // !! Replace this with your database URL !!
        val dbUrl = "https://feedloop-f5658-default-rtdb.europe-west1.firebasedatabase.app"
        database = Firebase.database(dbUrl).reference.child("posts")

        // 2. Setup RecyclerView
        setupRecyclerView()

        // 3. Start listening for data
        startFirebaseListener()
    }

    private fun setupRecyclerView() {
        // Initialize the adapter with an empty list
        postAdapter = PostAdapter(allPostsList)

        binding.feedRecyclerView.apply {
            // Use a LinearLayoutManager to show items in a vertical list
            layoutManager = LinearLayoutManager(context).apply {
                reverseLayout = true // Show newest items at the top
                stackFromEnd = true  // Start from the top
            }
            adapter = postAdapter
        }
    }

    private fun startFirebaseListener() {
        postListener = object : ValueEventListener {
            // This is called once when the listener is attached,
            // and again every time the data at "posts" changes.
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("FeedListFragment", "Data changed! ${snapshot.childrenCount} posts.")
                val newPosts = mutableListOf<Post>()

                // Loop through all the "child" snapshots (each is a single post)
                for (postSnapshot in snapshot.children) {
                    // Convert the snapshot into our Post data class
                    val post = postSnapshot.getValue(Post::class.java)
                    if (post != null) {
                        val key=postSnapshot.key
                        newPosts.add(post.copy(key=key))
                    }
                }

                // 4. Update the adapter's list
                postAdapter.updatePosts(newPosts)
            }

            override fun onCancelled(error: DatabaseError) {
                // Failed to read value
                Log.w("FeedListFragment", "Failed to read value.", error.toException())
            }
        }


        database.addValueEventListener(postListener)
    }

    override fun onDestroyView() {
        super.onDestroyView()

        if (::database.isInitialized) {
            database.removeEventListener(postListener)
        }
        _binding = null
    }
}