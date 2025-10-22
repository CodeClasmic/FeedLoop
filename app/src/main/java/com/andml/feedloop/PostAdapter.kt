package com.andml.feedloop

import android.content.Intent // <-- ADD THIS
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.andml.feedloop.databinding.ItemPostBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostAdapter(private val postList: MutableList<Post>) :
    RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {
        private val dateFormatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

        fun bind(post: Post) {
            binding.postTextView.text = post.text
            binding.timestampTextView.text = dateFormatter.format(Date(post.timestamp))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        // --- START NEW CODE ---
        // Set up the click listener for the whole item
        val holder = PostViewHolder(binding)
        holder.itemView.setOnClickListener {
            val position = holder.adapterPosition
            // Ensure the position is valid
            if (position != RecyclerView.NO_POSITION) {
                val post = postList[position]
                launchDetailActivity(holder.itemView.context, post.key)
            }
        }
        return holder
        // --- END NEW CODE ---
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(postList[position])
    }

    override fun getItemCount(): Int {
        return postList.size
    }

    fun updatePosts(newPosts: List<Post>) {
        postList.clear()
        postList.addAll(newPosts)
        postList.sortByDescending { it.timestamp }
        notifyDataSetChanged()
    }

    // --- START NEW FUNCTION ---
    private fun launchDetailActivity(context: android.content.Context, postKey: String?) {
        if (postKey == null) return // Don't do anything if the key is missing

        // We will create PostDetailActivity next
        val intent = Intent(context, PostDetailActivity::class.java).apply {
            // Pass the unique post key to the new activity
            putExtra("POST_KEY", postKey)
        }
        context.startActivity(intent)
    }

}

