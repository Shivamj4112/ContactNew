package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemBlockBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible

class BlockAdapter(
    private val context: Context,
    private var blockList: List<BlockContact>,
    private val callback: (BlockContact, Int) -> Unit,
    private val resultCallBack: (Int) -> Unit,
) : RecyclerView.Adapter<BlockAdapter.ViewHolder>(), Filterable {
    private var filteredList: List<BlockContact> = blockList

    inner class ViewHolder(val binding: ItemBlockBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemBlockBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    @SuppressLint("StringFormatMatches")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val blockNumber = filteredList[position]
        holder.binding.blockNumber.text =
            String.format(context.getString(R.string.number_format, blockNumber.originalNumber))
        if (blockNumber.contactName.isEmpty()) holder.binding.blockName.gone() else holder.binding.blockName.visible()
        holder.binding.blockName.text = blockNumber.contactName

        holder.binding.removeNumber.setOnClickListener {
            callback.invoke(blockNumber, position)
        }
    }

    fun updateList(list: List<BlockContact>) {
        blockList = list
        filteredList = blockList
        notifyDataSetChanged()
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val filterResults = FilterResults()
                if (constraint.isNullOrEmpty()) {
                    filterResults.values = mutableListOf<BlockContact>()
                } else {
                    val filteredItems = blockList.filter { items ->
                        items.originalNumber.contains(
                            constraint, true
                        ) || items.contactName.contains(constraint, true)
                    }
                    filterResults.values = filteredItems
                }
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredList = results?.values as List<BlockContact>? ?: mutableListOf()
                resultCallBack.invoke(filteredList.size)
                notifyDataSetChanged()
            }
        }
    }
}