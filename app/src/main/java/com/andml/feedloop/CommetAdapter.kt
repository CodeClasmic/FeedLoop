package com.andml.feedloop

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.andml.feedloop.databinding.ItemCommentBinding // Auto-generated
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CommentAdapter(private val commentList: MutableList<Comment>) :
    RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    inner class CommentViewHolder(val binding: ItemCommentBinding) : RecyclerView.ViewHolder(binding.root) {
        private val dateFormatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

        fun bind(comment: Comment) {
            binding.commentText.text = comment.text
            // Handle the case where the timestamp is null (while server is writing)
            binding.commentTimestamp.text = comment.timestamp?.let { dateFormatter.format(it) } ?: "sending..."
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding = ItemCommentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(commentList[position])
    }

    override fun getItemCount(): Int = commentList.size

    // This function updates the list and tells the RecyclerView to refresh
    fun updateComments(newComments: List<Comment>) {
        commentList.clear()
        commentList.addAll(newComments)
        notifyDataSetChanged() // This is the line that redraws the list
    }
}