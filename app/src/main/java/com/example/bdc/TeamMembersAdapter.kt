package com.example.bdc

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

data class TeamMember(
    val id: String,
    val name: String,
    val description: String,
    val expertise: String,
    val image: String
)

class TeamMembersAdapter(
    private val context: Context,
    private val members: List<TeamMember>
) : RecyclerView.Adapter<TeamMembersAdapter.ViewHolder>() {

    inner class ViewHolder(private val card: MaterialCardView) : RecyclerView.ViewHolder(card) {
        private val memberName = card.findViewById<TextView>(R.id.memberName)
        private val memberExpertise = card.findViewById<TextView>(R.id.memberExpertise)
        private val memberDescription = card.findViewById<TextView>(R.id.memberDescription)

        fun bind(member: TeamMember) {
            memberName.text = member.name
            memberExpertise.text = member.expertise
            memberDescription.text = member.description

            card.setOnClickListener {
                val intent = Intent(context, TeamMemberDetailsActivity::class.java)
                intent.putExtra("member_id", member.id)
                intent.putExtra("member_name", member.name)
                intent.putExtra("member_description", member.description)
                intent.putExtra("member_expertise", member.expertise)
                context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_team_member, parent, false) as MaterialCardView
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(members[position])
    }

    override fun getItemCount() = members.size
}
