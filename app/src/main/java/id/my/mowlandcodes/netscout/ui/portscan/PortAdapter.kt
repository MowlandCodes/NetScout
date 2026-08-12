package id.my.mowlandcodes.netscout.ui.portscan

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.my.mowlandcodes.netscout.data.scanner.PortResult
import id.my.mowlandcodes.netscout.data.scanner.PortStatus
import id.my.mowlandcodes.netscout.databinding.ItemPortResultBinding

class PortAdapter(
    private val onAuditCveClicked: (PortResult) -> Unit
) : ListAdapter<PortResult, PortAdapter.PortViewHolder>(PortDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PortViewHolder {
        val binding = ItemPortResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PortViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PortViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PortViewHolder(private val binding: ItemPortResultBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(result: PortResult) {
            binding.tvPortNumber.text = "Port ${result.port}"
            binding.tvServiceName.text = "(${result.serviceName})"
            binding.tvPortResponseTime.text = "Latency: ${result.responseTimeMs} ms"

            if (result.status == PortStatus.OPEN) {
                binding.tvPortStatusBadge.text = "OPEN"
                binding.tvPortStatusBadge.setTextColor(Color.parseColor("#2E7D32")) // Dark Green
                binding.btnAuditCve.visibility = View.VISIBLE
            } else {
                binding.tvPortStatusBadge.text = "CLOSED"
                binding.tvPortStatusBadge.setTextColor(Color.parseColor("#C62828")) // Dark Red
                binding.btnAuditCve.visibility = View.GONE
            }

            binding.btnAuditCve.setOnClickListener {
                onAuditCveClicked(result)
            }
        }
    }

    class PortDiffCallback : DiffUtil.ItemCallback<PortResult>() {
        override fun areItemsTheSame(oldItem: PortResult, newItem: PortResult): Boolean {
            return oldItem.port == newItem.port
        }

        override fun areContentsTheSame(oldItem: PortResult, newItem: PortResult): Boolean {
            return oldItem == newItem
        }
    }
}
