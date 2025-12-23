package com.example.tvapp

import android.os.Bundle
import android.view.View
import androidx.leanback.app.RowsSupportFragment
import androidx.leanback.widget.ArrayObjectAdapter
import androidx.leanback.widget.FocusHighlight
import androidx.leanback.widget.HeaderItem
import androidx.leanback.widget.ListRow
import androidx.leanback.widget.ListRowPresenter
import androidx.leanback.widget.OnItemViewClickedListener
import androidx.leanback.widget.OnItemViewSelectedListener
import androidx.leanback.widget.Presenter
import androidx.leanback.widget.Row
import androidx.leanback.widget.RowPresenter
import com.example.tvapp.utils.CarouselTiltHelper

class ListFragment : RowsSupportFragment() {

    private var itemSelectedListener: ((DataModel.Result.Detail) -> Unit)? = null
    private var itemClickListener: ((DataModel.Result.Detail) -> Unit)? = null

    private val listRowPresenter = object : ListRowPresenter(FocusHighlight.ZOOM_FACTOR_NONE) {
        override fun onBindRowViewHolder(holder: RowPresenter.ViewHolder, item: Any?) {
            super.onBindRowViewHolder(holder, item)
            
            val listRowHolder = holder as? ListRowPresenter.ViewHolder
            listRowHolder?.gridView?.let { gridView ->
                CarouselTiltHelper.apply(gridView)
            }
        }
    }

    private val rootAdapter = ArrayObjectAdapter(listRowPresenter)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = rootAdapter

        setOnItemViewSelectedListener(ItemViewSelectedListener())
        onItemViewClickedListener = ItemViewClickedListener()
    }

    fun bindData(dataList: DataModel) {
        dataList.result.forEach { result ->
            val rowAdapter = ArrayObjectAdapter(ItemPresenter())

            result.details.forEach { detail ->
                rowAdapter.add(detail)
            }

            val headerItem = HeaderItem(result.title)
            val listRow = ListRow(headerItem, rowAdapter)
            rootAdapter.add(listRow)
        }
    }

    fun setOnContentSelectedListener(listener: (DataModel.Result.Detail) -> Unit) {
        itemSelectedListener = listener
    }

    fun setOnItemClickListener(listener: (DataModel.Result.Detail) -> Unit) {
        itemClickListener = listener
    }

    inner class ItemViewSelectedListener : OnItemViewSelectedListener {
        override fun onItemSelected(
            itemViewHolder: Presenter.ViewHolder?,
            item: Any?,
            rowViewHolder: RowPresenter.ViewHolder?,
            row: Row?
        ) {
            val detail = item as? DataModel.Result.Detail ?: return
            itemSelectedListener?.invoke(detail)

            val listRowHolder = rowViewHolder as? ListRowPresenter.ViewHolder
            listRowHolder?.gridView?.post {
                CarouselTiltHelper.apply(listRowHolder.gridView)
            }
        }
    }

    inner class ItemViewClickedListener : OnItemViewClickedListener {
        override fun onItemClicked(
            itemViewHolder: Presenter.ViewHolder?,
            item: Any?,
            rowViewHolder: RowPresenter.ViewHolder?,
            row: Row?
        ) {
            val detail = item as? DataModel.Result.Detail ?: return
            itemClickListener?.invoke(detail)
        }
    }
}
