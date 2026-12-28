package com.dynamicdevapps.muteunknown.ui

import android.content.res.ColorStateList
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.dynamicdevapps.muteunknown.R
import com.dynamicdevapps.muteunknown.data.ActivityEvent
import com.dynamicdevapps.muteunknown.data.FilterAction
import com.dynamicdevapps.muteunknown.databinding.ItemActivityEventBinding

class ActivityEventAdapter(
    private val onClick: (ActivityEvent) -> Unit
) : RecyclerView.Adapter<ActivityEventAdapter.ViewHolder>() {

    private var items: List<ActivityEvent> = emptyList()

    fun submitList(newItems: List<ActivityEvent>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemActivityEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(
        private val binding: ItemActivityEventBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(event: ActivityEvent) {
            val ctx = binding.root.context

            val (badgeBgRes, badgeFgRes, badgeLabel) = when (event.action) {
                FilterAction.ALLOWED -> Triple(R.color.badge_allowed_bg, R.color.badge_allowed_fg, "Allowed")
                FilterAction.VIBRATED -> Triple(R.color.badge_vibrated_bg, R.color.badge_vibrated_fg, "Vibrated")
                FilterAction.REJECTED -> Triple(R.color.badge_muted_bg, R.color.badge_muted_fg, "Rejected")
                FilterAction.MUTED -> Triple(R.color.badge_muted_bg, R.color.badge_muted_fg, "Muted")
            }

            val badgeBg = ContextCompat.getColor(ctx, badgeBgRes)
            val badgeFg = ContextCompat.getColor(ctx, badgeFgRes)

            ImageViewCompat.setImageTintList(binding.ivCallIcon, ColorStateList.valueOf(badgeFg))

            binding.tvCaller.text = event.callerDisplay
            val relTime = DateUtils.getRelativeTimeSpanString(
                event.timestamp,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            )
            binding.tvReasonAndTime.text = "${event.reason} • $relTime"

            binding.tvActionBadge.text = badgeLabel
            binding.tvActionBadge.backgroundTintList = ColorStateList.valueOf(badgeBg)
            binding.tvActionBadge.setTextColor(badgeFg)

            binding.root.setOnClickListener { onClick(event) }
        }
    }
}
