package com.example.bdc

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bdc.databinding.ItemBloodRequestBinding

class BloodRequestAdapter(
    private val context: Context,
    private val requests: MutableList<BloodRequest>,
    private val onCardClick: (BloodRequest) -> Unit,
    private val onRespondClick: (BloodRequest) -> Unit
) : RecyclerView.Adapter<BloodRequestAdapter.BloodRequestViewHolder>() {

    inner class BloodRequestViewHolder(private val binding: ItemBloodRequestBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(request: BloodRequest) {
            binding.apply {
                patientNameText.text = request.patientName
                bloodGroupBadge.text = request.bloodGroup
                hospitalNameText.text = request.hospitalName
                contactNumberText.text = request.contactNumber
                
                urgencyBadge.apply {
                    text = request.urgency
                    setBackgroundColor(
                        if (request.urgency == "Emergency")
                            context.getColor(android.R.color.holo_red_dark)
                        else
                            context.getColor(android.R.color.holo_orange_light)
                    )
                }
                
                respondButton.setOnClickListener {
                    onRespondClick(request)
                }
                
                root.setOnClickListener {
                    onCardClick(request)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BloodRequestViewHolder {
        val binding = ItemBloodRequestBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BloodRequestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BloodRequestViewHolder, position: Int) {
        holder.bind(requests[position])
    }

    override fun getItemCount(): Int = requests.size

    fun addRequest(request: BloodRequest) {
        requests.add(0, request)
        notifyItemInserted(0)
    }
}
