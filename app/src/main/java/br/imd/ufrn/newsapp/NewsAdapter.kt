package br.imd.ufrn.newsapp

import android.content.Context
import android.content.Intent
import android.content.res.TypedArray
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat.startActivity
import com.squareup.picasso.Picasso


class NewsAdapter(
    private var ctx: Context,
    private var news: List<NewsModel>
):BaseAdapter(){

    private val holdImg: TypedArray by lazy{
        ctx.resources.obtainTypedArray(R.array.hold)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val nNews = news[position]
        val holder: ViewHolder
        val row: View

        if(convertView == null){
            row = LayoutInflater.from(ctx).inflate(R.layout.item_news, parent, false)
            holder = ViewHolder(row)
            row.tag = holder
        }else{
            row = convertView
            holder = convertView.tag as ViewHolder
        }

        row.setOnClickListener(){
            val intent = Intent()
            intent.action = Intent.ACTION_VIEW
            intent.addCategory(Intent.CATEGORY_BROWSABLE)
            intent.data = Uri.parse(holder.url)
            this.ctx.startActivity(intent)
        }

        Picasso.get().load(nNews.imagelink).into(holder.imagelink)
        holder.head.text = nNews.head
        holder.title.text = nNews.title
        holder.url = nNews.url

        return row
    }

    override fun getItem(position: Int): Any = news[position]
    override fun getItemId(position: Int): Long = position.toLong()
    override fun getCount(): Int = news.size

    companion object{
        data class ViewHolder(val view: View){
            //val newslink: ImageView = view.findViewById(R.id.npLink)
            val imagelink: ImageView = view.findViewById(R.id.image)
            val head: TextView = view.findViewById(R.id.npHead)
            val title: TextView = view.findViewById(R.id.npTitle)
            var url: String = ""
        }
    }


}