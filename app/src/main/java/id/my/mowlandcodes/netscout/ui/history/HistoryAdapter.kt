package id.my.mowlandcodes.netscout.ui.history

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.my.mowlandcodes.netscout.data.local.model.ScanSessionWithDetails
import id.my.mowlandcodes.netscout.databinding.ItemHistorySessionBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private val onEditNoteClicked: (ScanSessionWithDetails) -> Unit,
    private val onDeleteClicked: (ScanSessionWithDetails) -> Unit
) : ListAdapter<ScanSessionWithDetails, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistorySessionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HistoryViewHolder(private val binding: ItemHistorySessionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

        fun bind(item: ScanSessionWithDetails) {
            val session = item.session
            binding.tvSessionTarget.text = "Target: ${session.target}"
            binding.tvSessionTypeBadge.text = session.type

            if (session.type == "SUBNET") {
                binding.tvSessionTypeBadge.setBackgroundColor(Color.parseColor("#E3F2FD"))
                binding.tvSessionTypeBadge.setTextColor(Color.parseColor("#1565C0"))
                val aliveCount = item.hosts.count { it.isAlive }
                binding.tvSessionSummary.text = "Discovered $aliveCount active host(s)."
            } else {
                binding.tvSessionTypeBadge.setBackgroundColor(Color.parseColor("#F3E5F5"))
                binding.tvSessionTypeBadge.setTextColor(Color.parseColor("#6A1B9A"))
                val openCount = item.ports.count { it.status == "OPEN" }
                binding.tvSessionSummary.text = "Found $openCount open port(s) out of ${item.ports.size} probed."
            }

            binding.tvSessionTimestamp.text = dateFormat.format(Date(session.timestamp))

            val firstNote = item.notes.firstOrNull()
            if (firstNote != null && firstNote.note.isNotBlank()) {
                binding.tvRemediationNote.visibility = View.VISIBLE
                binding.tvRemediationNote.text = "Note: ${firstNote.note}"
            } else {
                binding.tvRemediationNote.visibility = View.GONE
            }

            binding.btnEditNote.setOnClickListener {
                onEditNoteClicked(item)
            }

            binding.btnDeleteSession.setOnClickListener {
                onDeleteClicked(item)
            }
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<ScanSessionWithDetails>() {
        override fun areItemsTheSame(
            oldItem: ScanSessionWithDetails,
            newItem: ScanSessionWithDetails
        ): Boolean {
            return oldItem.session.id == newItem.session.id
        }

        override fun areContentsTheSame(
            oldItem: ScanSessionWithDetails,
            newItem: ScanSessionWithDetails
        ): Boolean {
            return oldItem == newItem
        }
    }
}
