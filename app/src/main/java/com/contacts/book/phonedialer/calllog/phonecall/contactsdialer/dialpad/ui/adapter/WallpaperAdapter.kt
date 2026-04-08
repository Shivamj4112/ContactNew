package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemWallpaperBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref

class WallpaperAdapter(
    private val context: Context,
    private var list: ArrayList<String>,
    private val callBack: (String) -> Unit,
) : RecyclerView.Adapter<WallpaperAdapter.BgViewHolder>() {

    inner class BgViewHolder(val binding: ItemWallpaperBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BgViewHolder {
        return BgViewHolder(
            ItemWallpaperBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun updateLIst(wallpaperList: ArrayList<String>) {
        this.list = wallpaperList
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: BgViewHolder, position: Int) {
        if (SharedPref.callBgFromType == 0 && SharedPref.callBgFromDrawable == list[position]) {
            holder.binding.check.visibility = View.VISIBLE
        } else {
            holder.binding.check.visibility = View.GONE
        }
        val drawableResId = context.resources.getIdentifier(list[position], "drawable", context.packageName)
        val drawable = ContextCompat.getDrawable(context, drawableResId)
        Glide.with(context).load(drawable).into(holder.binding.bg)
        holder.itemView.setOnClickListener {
            callBack.invoke(list[position])
        }
    }
}