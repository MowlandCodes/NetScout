package id.my.mowlandcodes.netscout.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.my.mowlandcodes.netscout.data.scanner.DiscoveredHost
import id.my.mowlandcodes.netscout.databinding.ItemDiscoveredHostBinding

class HostAdapter(
    private val onPortScanClicked: (DiscoveredHost) -> Unit
) : ListAdapter<DiscoveredHost, HostAdapter.HostViewHolder>(HostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HostViewHolder {
        val binding = ItemDiscoveredHostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HostViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HostViewHolder(private val binding: ItemDiscoveredHostBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(host: DiscoveredHost) {
            binding.tvHostIp.text = host.ipAddress

            if (host.hostname != null) {
                binding.tvHostname.text = host.hostname
                binding.tvHostname.visibility = View.VISIBLE
            } else {
                binding.tvHostname.visibility = View.GONE
            }

            binding.tvResponseTime.text = "Response: ${host.responseTimeMs} ms"

            binding.btnScanPort.setOnClickListener {
                onPortScanClicked(host)
            }
        }
    }

    class HostDiffCallback : DiffUtil.ItemCallback<DiscoveredHost>() {
        override fun areItemsTheSame(oldItem: DiscoveredHost, newItem: DiscoveredHost): Boolean {
            return oldItem.ipAddress == newItem.ipAddress
        }

        override fun areContentsTheSame(oldItem: DiscoveredHost, newItem: DiscoveredHost): Boolean {
            return oldItem == newItem
        }
    }
}
