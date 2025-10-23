package com.example.cric_stat

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cric_stat.databinding.ActivitySingupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Singup : AppCompatActivity() {

    private lateinit var binding: ActivitySingupBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySingupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        binding.Singupbutton.setOnClickListener {
            val email = binding.singupEmail.text.toString()
            val password = binding.singupPassword.text.toString()
            val rePassword = binding.singuprePassword.text.toString()

            val selectedRoleId = binding.Radiogroup.checkedRadioButtonId
            val role = when (selectedRoleId) {
                R.id.Scorreryes -> "scorer"
                R.id.Scorrerno-> "user"
                else -> ""
            }


            if (email.isNotEmpty() && password.isNotEmpty() && rePassword.isNotEmpty() && role.isNotEmpty()) {
                if (password == rePassword) {

                    firebaseAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener {
                        if (it.isSuccessful) {
                            val userId = firebaseAuth.currentUser?.uid ?: return@addOnCompleteListener

                            val userMap = hashMapOf(
                                "email" to email,
                                "role" to role
                            )

                            // Save role in Firestore
                            firestore.collection("users").document(userId).set(userMap)
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Signup successful", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this, loging::class.java))
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(this, "Error saving role: ${e.message}", Toast.LENGTH_SHORT).show()
                                }

                        } else {
                            Toast.makeText(this, it.exception.toString(), Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "All fields and role must be filled", Toast.LENGTH_SHORT).show()
            }
        }

        binding.siginredirect.setOnClickListener {
            val logingIntent = Intent(this, loging::class.java)
            startActivity(logingIntent)
        }
    }
}


