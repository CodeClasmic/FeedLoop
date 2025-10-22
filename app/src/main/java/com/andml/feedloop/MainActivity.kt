package com.andml.feedloop


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.andml.feedloop.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        auth = Firebase.auth

        binding.loginButton.setOnClickListener {
            performAnonymousLogin()
        }
    }

    override fun onStart() {
        super.onStart()
        // 5. Check if user is already signed in when the app starts
        val currentUser = auth.currentUser
        if (currentUser != null) {
            Log.d("MainActivity", "User already logged in: ${currentUser.uid}")
            navigateToHome()
        } else {
            Log.d("MainActivity", "User not logged in.")
        }
    }

    private fun performAnonymousLogin() {
        // Show loading spinner and hide button
        binding.loadingProgressBar.visibility = View.VISIBLE
        binding.loginButton.visibility = View.GONE

        auth.signInAnonymously()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign in success
                    Log.d("MainActivity", "signInAnonymously:success")
                    Toast.makeText(baseContext, "Login successful.", Toast.LENGTH_SHORT).show()
                    navigateToHome()

                } else {

                    Log.w("MainActivity", "signInAnonymously:failure", task.exception)
                    Toast.makeText(baseContext, "Authentication failed.", Toast.LENGTH_SHORT).show()

                    // Reset UI
                    binding.loadingProgressBar.visibility = View.GONE
                    binding.loginButton.visibility = View.VISIBLE
                }
            }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)

        finish()
    }
}