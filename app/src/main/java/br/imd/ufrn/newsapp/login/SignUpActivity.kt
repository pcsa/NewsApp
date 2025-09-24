package br.imd.ufrn.newsapp.login

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import br.imd.ufrn.newsapp.R
import br.imd.ufrn.newsapp.User
import br.imd.ufrn.newsapp.UserArea
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase

class SignUpActivity : AppCompatActivity(), View.OnClickListener {

    private var edtTxtName: EditText? = null
    private var edtTxtEmail: EditText? = null
    private var edtTxtPassword: EditText? = null
    private var progressBar: ProgressBar? = null
    private var mAuth: FirebaseAuth? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        mAuth = FirebaseAuth.getInstance()

        findViewById<Button>(R.id.signUp).setOnClickListener(this)
        edtTxtName = findViewById(R.id.regName)
        edtTxtEmail = findViewById(R.id.regEmail)
        edtTxtPassword = findViewById(R.id.regPassword)
        progressBar = findViewById(R.id.regProgressBar)
    }

    public override fun onStart() {
        super.onStart()
        // Check if user is signed in (non-null) and update UI accordingly.
        val currentUser = mAuth?.currentUser
        if(currentUser != null){
            FirebaseAuth.getInstance().signOut()
        }
    }

    override fun onClick(v: View?) {
        registerUser()
    }

    private fun registerUser() {
        val name = edtTxtName?.text.toString().trim()
        val email = edtTxtEmail?.text.toString().trim()
        val password = edtTxtPassword?.text.toString().trim()

        if(name.isBlank()){
            edtTxtName?.error = "Name is required!"
            edtTxtName?.requestFocus()
            return
        }

        if(email.isBlank()){
            edtTxtEmail?.error = "Email is required!"
            edtTxtEmail?.requestFocus()
            return
        }

        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            edtTxtEmail?.error = "Please provide valid email address!"
            edtTxtEmail?.requestFocus()
            return
        }

        if(password.isBlank()){
            edtTxtPassword?.error = "Password is required!"
            edtTxtPassword?.requestFocus()
            return
        }

        if(password.isBlank()){
            edtTxtPassword?.error = "Password is required!"
            edtTxtPassword?.requestFocus()
            return
        }

        if(password.length < 6){
            edtTxtPassword?.error = "Password needs to have at least 6 characters!"
            edtTxtPassword?.requestFocus()
            return
        }

        progressBar?.visibility = View.VISIBLE

        mAuth!!.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if(task.isSuccessful){
                    Log.d("AuthXXNP", "createUserWithEmail:success")
                    Toast.makeText(
                        baseContext,
                        "Authentication succeeded.",
                        Toast.LENGTH_SHORT
                    ).show()
                    val user = mAuth?.currentUser
                    Log.d("AuthXXNP", "currentUser is "+user.toString())
                    writeNewUser(user!!.uid, name, email, password)
                    user.sendEmailVerification()
                    finish()
                }
                else{
                    Log.w("AuthXXNP", "createUserWithEmail:failure", task.exception)
                    Toast.makeText(
                        baseContext,
                        task.exception?.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
                progressBar?.visibility = View.GONE
            }
        intent = Intent(applicationContext, SignInActivity::class.java)
        finish()
        startActivity(intent)
    }
}

fun writeNewUser(userId: String, name: String, email: String, password: String)  {
    val user = User(name, email, password)

    val database = FirebaseDatabase.getInstance()
    val myRef = database.getReference("Users")

    myRef.child(userId).setValue(user)
        .addOnCompleteListener{ task ->
            if(task.isSuccessful) {
            Log.d("AuthXXNP", "writeUserWithEmail:success")
            } else {
                Log.w("AuthXXNP", "writeUserWithEmail:failure", task.exception)
            }
        }

}