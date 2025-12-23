package com.example.tvapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import com.bumptech.glide.Glide
import com.example.tvapp.utils.TiltAnimationHelper
import com.google.gson.Gson
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : FragmentActivity() {

    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var imgBanner: ImageView
    private lateinit var btnViewAll: Button
    private lateinit var listFragment: ListFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imgBanner = findViewById(R.id.img_banner)
        txtTitle = findViewById(R.id.title)
        txtDescription = findViewById(R.id.description)
        btnViewAll = findViewById(R.id.btn_view_all)

        // Add ListFragment
        listFragment = ListFragment()
        supportFragmentManager.beginTransaction()
            .add(R.id.list_fragment, listFragment)
            .commit()

        // Load JSON
        val gson = Gson()
        val reader = BufferedReader(InputStreamReader(assets.open("movies.json")))
        val dataList: DataModel = gson.fromJson(reader, DataModel::class.java)

        listFragment.bindData(dataList)

        // Update banner on focus
        listFragment.setOnContentSelectedListener { detail ->
            updateBanner(detail)
        }

        // Play SAME video on item click
        listFragment.setOnItemClickListener {
            val intent = Intent(this, PlayerActivity::class.java)
            intent.putExtra(
                "VIDEO_URL",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            )
            startActivity(intent)
        }

        // Apply tilt animation to View All button
        TiltAnimationHelper.applyTiltOnFocus(btnViewAll)

        // Open grid screen
        btnViewAll.setOnClickListener {
            startActivity(Intent(this, GridActivity::class.java))
        }

        // Initial banner
        dataList.result.firstOrNull()?.details?.firstOrNull()?.let {
            updateBanner(it)
        }
    }

    private fun updateBanner(detail: DataModel.Result.Detail) {
        txtTitle.text = detail.title
        txtDescription.text = detail.overview

        val backdropPath = detail.backdrop_path
        val url = if (backdropPath.isBlank()) {
            null
        } else {
            "https://www.themoviedb.org/t/p/w780$backdropPath"
        }

        Glide.with(this)
            .load(url ?: R.mipmap.ic_launcher)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(imgBanner)
    }
}
