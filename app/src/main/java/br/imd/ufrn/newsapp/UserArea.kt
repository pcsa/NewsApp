package br.imd.ufrn.newsapp

import android.content.Intent
import android.content.pm.ActivityInfo
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import br.imd.ufrn.newsapp.login.SignInActivity

class UserArea : AppCompatActivity(), FragmentSideBar.LOGIN {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_area)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        val fm : FragmentManager = supportFragmentManager
        val ft : FragmentTransaction = fm.beginTransaction()
        val sideBar: Fragment = FragmentSideBar()
        val content: Fragment = FragmentContent()

        ft.add(R.id.sideBarMenu,sideBar, "SideBarFragment")
        ft.add(R.id.content,content, "contentFragment")

        ft.addToBackStack(null)
        ft.commit()

    }

    override fun signIn() {
        intent = Intent(applicationContext, SignInActivity::class.java)
        finish()
        startActivity(intent)
    }
}