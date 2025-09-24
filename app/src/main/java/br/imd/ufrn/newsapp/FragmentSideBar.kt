package br.imd.ufrn.newsapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class FragmentSideBar: Fragment(), View.OnClickListener  {

    private var userName: TextView? = null
    private var filterRead: CheckBox? = null

    private var listener : LOGIN? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)

        if(context !is LOGIN){
            throw RuntimeException("Wrong context to listener| Expecting: CHANGE_ACTIVITY")
        }
        listener = context
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(R.layout.side_bar_menu, container, false)
        v.findViewById<Button>(R.id.signOut).setOnClickListener(this)
        v.findViewById<Button>(R.id.share).setOnClickListener(this)

        val user = FirebaseAuth.getInstance().currentUser
        val reference = FirebaseDatabase.getInstance().getReference("Users")
        val userID = user!!.uid

        reference.child(userID).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val userProfile: User? = snapshot.getValue(User::class.java)

                if (userProfile != null) {
                    userName?.text = userProfile.username
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(v.context, error.message, Toast.LENGTH_LONG).show()
            }
        })


        userName = v.findViewById(R.id.userName)
        filterRead = v.findViewById(R.id.filterRead)

        return v
    }

    override fun onClick(v: View?) {
        when(v?.id){
            R.id.signOut -> {
                FirebaseAuth.getInstance().signOut()
                listener?.signIn()
            }
            R.id.share -> {
                ShareMe("https://firenews2app.page.link/invited")
            }
        }

    }
    private fun ShareMe(url: String) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, url)
        startActivity(Intent.createChooser(intent, "Share Via"))
    }
    interface LOGIN{
        fun signIn()
    }
}