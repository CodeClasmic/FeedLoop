package com.andml.feedloop

import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge // Import
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat // Import
import androidx.core.view.WindowInsetsCompat // Import
import androidx.recyclerview.widget.LinearLayoutManager
import com.andml.feedloop.databinding.ActivityPostDetailBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.*
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostDetailBinding
    private var postKey: String? = null

    // Realtime Database (for original post)
    private lateinit var rtDatabase: DatabaseReference

    // Cloud Firestore
    private lateinit var db: FirebaseFirestore
    private lateinit var commentsCollection: CollectionReference
    private lateinit var auth: FirebaseAuth

    // Comments RecyclerView
    private lateinit var commentAdapter: CommentAdapter
    private val commentList = mutableListOf<Comment>() // This list is passed to the adapter

    private val dateFormatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Enable Edge-to-Edge
        enableEdgeToEdge()

        // 2. Set up binding
        binding = ActivityPostDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 3. FIX: Add listener for system bars and keyboard
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val allInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            // Apply insets as padding to the root
            view.setPadding(allInsets.left, allInsets.top, allInsets.right, allInsets.bottom)
            WindowInsetsCompat.CONSUMED
        }

        // 4. Get Post Key
        postKey = intent.getStringExtra("POST_KEY")
        if (postKey == null) {
            Log.e("PostDetailActivity", "No POST_KEY found, finishing activity.")
            Toast.makeText(this, "Error: Could not load post.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 5. Initialize Databases and Auth
        // !! Make sure this URL is correct !!
        val dbUrl = "https://feedloop-f5658-default-rtdb.europe-west1.firebasedatabase.app"
        rtDatabase = Firebase.database(dbUrl).reference

        db = Firebase.firestore
        auth = Firebase.auth

        // This path MUST match your Firestore Rules
        commentsCollection = db.collection("posts").document(postKey!!).collection("comments")

        // 6. Load data
        loadOriginalPost()
        setupCommentSection()
    }

    private fun loadOriginalPost() {
        val postRef = rtDatabase.child("posts").child(postKey!!)
        postRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val post = snapshot.getValue(Post::class.java)
                if (post != null) {
                    binding.postDetailText.text = post.text
                    binding.postDetailTimestamp.text = dateFormatter.format(Date(post.timestamp))
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.w("PostDetailActivity", "loadPost:onCancelled", error.toException())
            }
        })
    }

    private fun setupCommentSection() {
        // Setup the RecyclerView
        commentAdapter = CommentAdapter(commentList) // Pass the Activity's list to the adapter
        binding.commentsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@PostDetailActivity)
            adapter = commentAdapter
        }

        // Setup the send button
        binding.sendCommentButton.setOnClickListener {
            sendComment()
        }

        // Start listening for new comments
        listenForComments()
    }

    private fun listenForComments() {
        commentsCollection
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.w("PostDetailActivity", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshots == null) {
                    Log.w("PostDetailActivity", "Snapshot listener returned null snapshots.")
                    return@addSnapshotListener
                }

                val newComments = mutableListOf<Comment>()
                for (doc in snapshots.documents) {
                    // Try to convert document. If it fails (due to bad data class), post will be null.
                    val comment = doc.toObject(Comment::class.java)
                    if (comment != null) {
                        newComments.add(comment)
                    } else {
                        Log.w("PostDetailActivity", "Failed to parse a comment document: ${doc.id}")
                    }
                }

                // FIX: Add a Toast for debugging
                Toast.makeText(this, "Loaded ${newComments.size} comments", Toast.LENGTH_SHORT).show()
                Log.d("PostDetailActivity", "Comments loaded: ${newComments.size}")

                // Update the adapter (which updates the list)
                commentAdapter.updateComments(newComments)

                // Scroll to the bottom
                if (newComments.isNotEmpty()) {
                    binding.commentsRecyclerView.scrollToPosition(newComments.size - 1)
                }
            }
    }

    private fun sendComment() {
        val commentText = binding.commentEditText.text.toString().trim()
        val uid = auth.currentUser?.uid

        if (commentText.isEmpty()) {
            Toast.makeText(this, "Comment can't be empty", Toast.LENGTH_SHORT).show()
            return
        }
        if (uid == null) {
            Toast.makeText(this, "Error: Not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        // Create a new comment object
        val comment = Comment(text = commentText, uid = uid)

        // Add the new comment to the 'comments' sub-collection
        commentsCollection.add(comment)
            .addOnSuccessListener {
                Log.d("PostDetailActivity", "Comment added successfully!")
                binding.commentEditText.text?.clear()
                hideKeyboard()
            }
            .addOnFailureListener { e ->
                // FIX: More explicit error logging
                Log.e("PostDetailActivity", "Error adding comment", e)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun hideKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }
}