package com.example.dishdash.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dishdash.DetailsActivity
import com.example.dishdash.databinding.PopularitemBinding

class PopularAdapter(private val items:List<String>, private val price:List<String>, private val image:List<Int>
, private val requireContext:Context): RecyclerView.Adapter<PopularAdapter.PopularViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularViewHolder {
        return PopularViewHolder(PopularitemBinding.inflate(LayoutInflater.from(parent.context),parent,false))
    }

    override fun onBindViewHolder(holder: PopularViewHolder, position: Int) {
        val item = items[position]
        val image = image[position]
        val price = price[position]
        holder.bind(item,price,image)

        holder.itemView.setOnClickListener {
            val intent = Intent(requireContext , DetailsActivity::class.java)
            intent.putExtra("MenuItemName", item)
            intent.putExtra("MenuItemImage", image)
            requireContext.startActivity(intent)
        }

    }

    override fun getItemCount(): Int {
        return items.size
    }

    class PopularViewHolder (private val binding:PopularitemBinding):RecyclerView.ViewHolder(binding.root){
        private val imagesView = binding.imageView8
        fun bind(item: String, price: String , image: Int) {
            binding.foodNamePopular.text = item
            binding.pricePopular.text = price
            imagesView.setImageResource(image)
        }
    }
}
