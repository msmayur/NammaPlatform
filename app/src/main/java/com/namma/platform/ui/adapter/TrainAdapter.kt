package com.namma.platform.ui.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.namma.platform.R
import com.namma.platform.data.model.Train
import com.namma.platform.ui.TrainDetailActivity
import com.google.gson.Gson

class TrainAdapter(
    private val context: Context,
    private var trains: List<Train>
) : RecyclerView.Adapter<TrainAdapter.TrainViewHolder>() {

    inner class TrainViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTrainNameKannada: TextView = view.findViewById(R.id.tvTrainNameKannada)
        val tvTrainNameEnglish: TextView = view.findViewById(R.id.tvTrainNameEnglish)
        val tvTrainNumber: TextView = view.findViewById(R.id.tvTrainNumber)
        val tvPlatformNumber: TextView = view.findViewById(R.id.tvPlatformNumber)
        val tvDepartureTime: TextView = view.findViewById(R.id.tvDepartureTime)
        val btnViewCoach: Button = view.findViewById(R.id.btnViewCoach)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrainViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_train_card, parent, false)
        return TrainViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrainViewHolder, position: Int) {
        val train = trains[position]
        holder.tvTrainNameKannada.text = train.trainNameKannada
        holder.tvTrainNameEnglish.text = train.trainName
        holder.tvTrainNumber.text = "#${train.trainNumber}"
        holder.tvPlatformNumber.text = train.platform.toString()
        holder.tvDepartureTime.text = train.departureTime

        holder.btnViewCoach.setOnClickListener {
            val intent = Intent(context, TrainDetailActivity::class.java)
            intent.putExtra("train_json", Gson().toJson(train))
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = trains.size

    fun updateTrains(newTrains: List<Train>) {
        trains = newTrains
        notifyDataSetChanged()
    }
}
