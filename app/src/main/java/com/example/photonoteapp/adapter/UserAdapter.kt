package com.example.photonoteapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.example.photonoteapp.databinding.ItemUserBinding
import com.example.photonoteapp.models.User


class UserAdapter(var list : List<User>): RecyclerView.Adapter<UserAdapter.Vh>() {
    inner class Vh (var itemUserBinding : ItemUserBinding):RecyclerView.ViewHolder(itemUserBinding.root){
        fun onBind(user: User){

            itemUserBinding.name.text = user.name
            itemUserBinding.image.setImageURI(user.image.toUri())

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(ItemUserBinding.inflate(LayoutInflater.from(parent.context),parent,false))
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.onBind(list[position])
    }

}