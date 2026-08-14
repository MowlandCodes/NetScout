package id.my.mowlandcodes.netscout.ui.audit

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.my.mowlandcodes.netscout.data.model.CveItem
import id.my.mowlandcodes.netscout.databinding.ItemCveResultBinding

class CveAdapter(
    private val onItemClicked: (CveItem) -> Unit
) : ListAdapter<CveItem, CveAdapter.CveViewHolder>(CveDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CveViewHolder {
        val binding = ItemCveResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CveViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CveViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CveViewHolder(private val binding: ItemCveResultBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CveItem) {
            binding.tvCveId.text = item.id
            binding.tvCveDescription.text = item.description

            val scoreText = item.cvssScore?.let { String.format("%.1f", it) } ?: "N/A"
            binding.tvCvssBadge.text = "$scoreText ${item.severity}"

            val (bgColor, textColor) = getSeverityColors(item.severity)
            binding.tvCvssBadge.setBackgroundColor(bgColor)
            binding.tvCvssBadge.setTextColor(textColor)

            val pubDate = item.publishedDate?.take(10) ?: "Unknown"
            binding.tvPublishedDate.text = "Published: $pubDate"

            binding.btnViewDetails.setOnClickListener {
                onItemClicked(item)
            }
        }

        private fun getSeverityColors(severity: String): Pair<Int, Int> {
            return when (severity.uppercase()) {
                "CRITICAL" -> Pair(Color.parseColor("#FFEBEE"), Color.parseColor("#B71C1C"))
                "HIGH" -> Pair(Color.parseColor("#FFF3E0"), Color.parseColor("#E65100"))
                "MEDIUM" -> Pair(Color.parseColor("#FFFDE7"), Color.parseColor("#F57F17"))
                "LOW" -> Pair(Color.parseColor("#E8F5E9"), Color.parseColor("#1B5E20"))
                else -> Pair(Color.parseColor("#F5F5F5"), Color.parseColor("#616161"))
            }
        }
    }

    class CveDiffCallback : DiffUtil.ItemCallback<CveItem>() {
        override fun areItemsTheSame(oldItem: CveItem, newItem: CveItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: CveItem, newItem: CveItem): Boolean {
            return oldItem == newItem
        }
    }
}
