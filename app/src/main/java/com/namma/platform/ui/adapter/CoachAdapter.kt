package com.namma.platform.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.namma.platform.R
import com.namma.platform.data.model.Coach

class CoachAdapter(private val coaches: List<Coach>) : RecyclerView.Adapter<CoachAdapter.CoachViewHolder>() {

    class CoachViewHolder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoachViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_coach_block, parent, false)
        return CoachViewHolder(view)
    }

    override fun onBindViewHolder(holder: CoachViewHolder, position: Int) {
        val coach = coaches[position]
        // Bind coach data
    }

    override fun getItemCount() = coaches.size
}
