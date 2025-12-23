import android.os.Bundle
import androidx.leanback.app.VerticalGridSupportFragment
import androidx.leanback.widget.ArrayObjectAdapter
import androidx.leanback.widget.OnItemViewClickedListener
import androidx.leanback.widget.Presenter
import androidx.leanback.widget.Row
import androidx.leanback.widget.RowPresenter
import androidx.leanback.widget.VerticalGridPresenter
import com.example.tvapp.DataModel
import com.example.tvapp.GridPresenter
import com.example.tvapp.ItemPresenter
import com.google.gson.Gson
import java.io.BufferedReader
import java.io.InputStreamReader

class GridFragment : VerticalGridSupportFragment() {

    private lateinit var gridAdapter: ArrayObjectAdapter
    private lateinit var allItems: List<DataModel.Result.Detail>



    private var page = 1
    private val pageSize = 15
    private var isLoading = false

    private var itemClickListener: ((DataModel.Result.Detail) -> Unit)? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onItemViewClickedListener = ItemViewClickedListener()

        setGridPresenter(
            VerticalGridPresenter().apply {
                numberOfColumns = 5
            }
        )

        gridAdapter = ArrayObjectAdapter(GridPresenter())
        adapter = gridAdapter

        val gson = Gson()
        val reader = BufferedReader(
            InputStreamReader(requireContext().assets.open("movies.json"))
        )
        val dataList: DataModel = gson.fromJson(reader, DataModel::class.java)

        allItems = dataList.result.flatMap { it.details }

        // 👇 Add this: triggers when you select a near-end item
        setOnItemViewSelectedListener { _, item, _, _ ->
            val position = gridAdapter.indexOf(item)
            val threshold = 6
            if (!isLoading && position >= gridAdapter.size() - threshold) {
                loadNextPage()
            }
        }

        loadNextPage()


    }

    // Remove 'checkAndLoadMore()' function entirely, no longer needed!

    private fun loadNextPage() {
        if (isLoading) return
        isLoading = true

        val startIndex = (page - 1) * pageSize
        val endIndex = minOf(startIndex + pageSize, allItems.size)

        if (startIndex >= allItems.size) {
            isLoading = false
            return
        }

        gridAdapter.addAll(
            gridAdapter.size(),
            allItems.subList(startIndex, endIndex)
        )

        page++
        isLoading = false
    }

    fun setOnItemClickListener(listener: (DataModel.Result.Detail) -> Unit) {
        itemClickListener = listener
    }

    inner class ItemViewClickedListener : OnItemViewClickedListener {
        override fun onItemClicked(
            itemViewHolder: Presenter.ViewHolder?,
            item: Any?,
            rowViewHolder: RowPresenter.ViewHolder?,
            row: Row?
        ) {
            val detail = item as? DataModel.Result.Detail ?: return

            // Send click event to Activity
            itemClickListener?.invoke(detail)
        }
    }
}
