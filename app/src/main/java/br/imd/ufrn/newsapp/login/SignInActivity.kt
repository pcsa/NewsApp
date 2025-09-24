package br.imd.ufrn.newsapp.login

import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.*
import br.imd.ufrn.newsapp.R
import br.imd.ufrn.newsapp.UserArea
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks

class SignInActivity : AppCompatActivity(), View.OnClickListener  {

    private var edtTxtEmail: EditText? = null
    private var edtTxtPassword: EditText? = null
    private var progressBar: ProgressBar? = null
    private var resetPassword: TextView? = null
    private var login: Button? = null

    private var mAuth: FirebaseAuth? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        mAuth = FirebaseAuth.getInstance()

        edtTxtEmail = findViewById(R.id.email)
        edtTxtPassword = findViewById(R.id.password)
        progressBar = findViewById(R.id.progressBar)

        resetPassword = findViewById(R.id.forgotPassword)
        resetPassword?.setOnClickListener(this)

        login = findViewById(R.id.signIn)
        login?.setOnClickListener(this)

        checkForDynamicLinks()
    }

    override fun onStart() {
        super.onStart()
        checkForDynamicLinks()
    }

    override fun onClick(v: View?) {
        when(v?.id){
            R.id.forgotPassword -> {
                startActivity(Intent(applicationContext, ResetPasswordActivity::class.java))
            }
            R.id.signIn -> {
                userLogin()
            }
        }
    }

    private fun userLogin() {
        val email = edtTxtEmail?.text.toString().trim()
        val password = edtTxtPassword?.text.toString().trim()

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

        mAuth!!.signInWithEmailAndPassword(email, password).addOnCompleteListener(this){ task ->
            if(task.isSuccessful){
                Log.d("AuthXXNP", "AuthUserWithEmail:success")
                val user = mAuth?.currentUser
                Log.d("AuthXXNP", "currentUser is "+user.toString())

                if(user?.isEmailVerified == true){
                    goToUserArea()
                }else{
                    user?.sendEmailVerification()
                    Toast.makeText(this,"Check your email.",Toast.LENGTH_LONG).show()
                }

            }
            else{
                Log.w("AuthXXNP", "AuthUserWithEmail:failure", task.exception)
                Toast.makeText(
                    baseContext, task.exception?.message, Toast.LENGTH_LONG
                ).show()
            }
            progressBar?.visibility = View.GONE
        }
    }

    private fun checkForDynamicLinks() {
        FirebaseDynamicLinks.getInstance().getDynamicLink(intent).addOnSuccessListener() {
            var deeplink: Uri? = null
            if (it != null) {
                deeplink = it.link
            }
            if (deeplink != null) {
                val currentPage: String? = deeplink.getQueryParameter("curPage")
                if (currentPage.equals("2")) {
                    goToSignUp()
                }
            }
        }
    }

    private fun goToUserArea() {
        intent = Intent(applicationContext, UserArea::class.java)
        finish()
        startActivity(intent)
    }

    private fun goToSignUp() {
        intent = Intent(applicationContext, SignUpActivity::class.java)
        finish()
        startActivity(intent)
    }



}