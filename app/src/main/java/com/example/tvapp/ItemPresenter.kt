package com.example.tvapp

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.leanback.widget.Presenter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions

class ItemPresenter(
    private val onItemBound: (() -> Unit)? = null
) : Presenter() {

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_view, parent, false)

        val params = view.layoutParams
        params.width = getWidthInPercent(parent.context, 14)
        params.height = getHeightInPercent(parent.context, 35)
view.layoutParams = params

        view.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
        
        (view as? ViewGroup)?.let {
            it.clipChildren = false
            it.clipToPadding = false
        }

        return ViewHolder(view)
    }

    private fun getHeightInPercent(context: Context, percent: Int): Int {
        return (context.resources.displayMetrics.heightPixels * percent) / 100
    }

    private fun getWidthInPercent(context: Context, percent: Int): Int {
        return (context.resources.displayMetrics.widthPixels * percent) / 100
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, item: Any) {
        val imageView = viewHolder.view.findViewById<ImageView>(R.id.img_banner) ?: return
        val content = item as? DataModel.Result.Detail ?: return
        val context = viewHolder.view.context

        val posterPath = content.poster_path
        val cornerRadius = (context.resources.displayMetrics.density * 12).toInt()
        
        if (posterPath.isNullOrBlank()) {
            Glide.with(context)
                .load(R.mipmap.ic_launcher)
                .apply(RequestOptions.bitmapTransform(RoundedCorners(cornerRadius)))
                .into(imageView)
        } else {
            val url = "https://www.themoviedb.org/t/p/w500$posterPath"
            Glide.with(context)
                .load(url)
                .apply(RequestOptions.bitmapTransform(RoundedCorners(cornerRadius)))
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(imageView)
        }
    }

    override fun onUnbindViewHolder(viewHolder: ViewHolder) {}
}
