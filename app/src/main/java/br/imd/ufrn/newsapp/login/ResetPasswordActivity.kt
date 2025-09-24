package br.imd.ufrn.newsapp.login

import android.content.pm.ActivityInfo
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import br.imd.ufrn.newsapp.R
import com.google.firebase.auth.FirebaseAuth

class ResetPasswordActivity : AppCompatActivity(), View.OnClickListener {

    private var edtTxtEmail: EditText? = null
    private var resetPassword: Button? = null
    private var progressBar: ProgressBar? = null

    private var mAuth: FirebaseAuth? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        mAuth = FirebaseAuth.getInstance()

        edtTxtEmail = findViewById(R.id.resEmail)
        progressBar = findViewById(R.id.resProgressBar)

        resetPassword = findViewById(R.id.resPassword)
        resetPassword?.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        resetUserPassword()
    }

    private fun resetUserPassword() {
        val email = edtTxtEmail?.text.toString().trim()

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

        progressBar?.visibility = View.VISIBLE

        mAuth!!.sendPasswordResetEmail(email).addOnCompleteListener(this){task ->
            if(task.isSuccessful){
                Log.d("AuthXXNP", "SentEmail:success")
                Toast.makeText(this,"Check Your Email!", Toast.LENGTH_LONG).show()
                finish()
            }
            else{
                Log.w("AuthXXNP", "SentEmail:failure", task.exception)
                Toast.makeText(
                    baseContext, task.exception?.message,
                    Toast.LENGTH_SHORT
                ).show()
            }
            progressBar?.visibility = View.GONE
        }
    }
}