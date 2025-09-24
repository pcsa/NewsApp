package br.imd.ufrn.newsapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class FragmentContent: Fragment() {
    companion object{
        val newsList = mutableListOf<NewsModel>(
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link"),
            NewsModel("url", "SOME HEAD NEW", "SOME MINIMAL DESC","link")
        )
    }

    lateinit var adapter: NewsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reference = FirebaseDatabase.getInstance().getReference("News")

        reference.addListenerForSingleValueEvent(object: ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var i = 0
                snapshot.children.forEach {
                    val imageLink = it.child("imagelink").getValue(String::class.java).toString()
                    val head = it.child("head").getValue(String::class.java).toString()
                    newsList[i] = NewsModel(
                        imageLink,
                        head,
                        it.child("title").getValue(String::class.java).toString(),
                        it.child("newslink").getValue(String::class.java).toString()
                    )
                i+=1
                }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
            }
        })
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.content_news, container, false)
        val ctx = v!!.context
        val listView = ListView(ctx)
        adapter = NewsAdapter(ctx,newsList)
        listView.adapter = adapter
        return listView
    }
}