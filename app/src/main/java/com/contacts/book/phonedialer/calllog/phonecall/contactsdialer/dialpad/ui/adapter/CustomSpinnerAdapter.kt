package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.SpinnerItemBinding

class CustomSpinnerAdapter(
    val context: Context,
    private var items: List<Int>,
    private val callBack: (Int) -> Unit,
) : RecyclerView.Adapter<CustomSpinnerAdapter.SpinnerViewHolder>(), Filterable {
    private var filteredList: List<Int> = items

    inner class SpinnerViewHolder(val binding: SpinnerItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpinnerViewHolder {
        return SpinnerViewHolder(
            SpinnerItemBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    override fun onBindViewHolder(holder: SpinnerViewHolder, position: Int) {
        holder.binding.apply {
            tvSpinnerItem.text = filteredList[position].toString()
        }
        holder.binding.root.setOnClickListener {
            callBack.invoke(filteredList[position])
        }
    }

    fun submitList(list: List<Int>) {
        items = list
        filteredList = items
        notifyDataSetChanged()
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val filterResults = FilterResults()
                if (constraint.isNullOrEmpty()) {
                    filterResults.values = items
                } else {
                    val filteredItems = items.filter { items ->
                        items.toString().contains(constraint, true)

                    }
                    filterResults.values = filteredItems
                }
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredList = results?.values as List<Int>? ?: mutableListOf()
                notifyDataSetChanged()
            }
        }
    }
}