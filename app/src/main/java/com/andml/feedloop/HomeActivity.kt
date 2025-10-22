package com.andml.feedloop

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.commit
import com.andml.feedloop.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
       enableEdgeToEdge()

        binding= ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(savedInstanceState==null)
        {
            supportFragmentManager.commit {
                replace(R.id.fragment_container_view, FeedListFragment())
            }
        }

        binding.fabAddPost.setOnClickListener {
            val addPostSheet= AddPostBottomSheet()
            addPostSheet.show(supportFragmentManager, AddPostBottomSheet.TAG)
        }
    }
}