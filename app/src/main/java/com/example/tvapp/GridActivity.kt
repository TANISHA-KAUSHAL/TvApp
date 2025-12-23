package com.example.tvapp

import GridFragment
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.FragmentActivity

class GridActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grid)

        val gridFragment = GridFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.grid_container, gridFragment)
            .commit()

        gridFragment.setOnItemClickListener {
            val intent = Intent(this, PlayerActivity::class.java)
            intent.putExtra(
                "VIDEO_URL",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            )
            startActivity(intent)
        }
    }

}