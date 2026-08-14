package id.my.mowlandcodes.netscout.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import id.my.mowlandcodes.netscout.R
import id.my.mowlandcodes.netscout.data.scanner.DiscoveredHost
import id.my.mowlandcodes.netscout.databinding.FragmentDashboardBinding
import id.my.mowlandcodes.netscout.util.NetworkUtils
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var hostAdapter: HostAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        hostAdapter = HostAdapter { host ->
            val bundle = Bundle().apply {
                putString("targetIp", host.ipAddress)
            }
            if (findNavController().currentDestination?.id == R.id.dashboardFragment) {
                findNavController().navigate(R.id.action_global_portScanFragment, bundle)
            }
        }
        binding.rvDiscoveredHosts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = hostAdapter
        }
    }

    private fun setupListeners() {
        binding.btnStartScan.setOnClickListener {
            val currentState = viewModel.uiState.value
            if (currentState is DashboardUiState.Scanning) {
                viewModel.stopScan()
            } else {
                viewModel.startScan()
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.localIp.collect { ip ->
                        if (ip != null) {
                            val base = NetworkUtils.getSubnetBase(ip)
                            binding.tvSubnetInfo.text = "Local IP: $ip (Subnet: $base.0/24)"
                        } else {
                            binding.tvSubnetInfo.text = "Local IP: Unavailable (Connect to Wi-Fi)"
                        }
                    }
                }

                launch {
                    viewModel.uiState.collect { state ->
                        renderState(state)
                    }
                }
            }
        }
    }

    private fun renderState(state: DashboardUiState) {
        when (state) {
            is DashboardUiState.Initial -> {
                binding.progressBarScan.visibility = View.GONE
                binding.tvScanProgressStatus.visibility = View.GONE
                binding.btnStartScan.text = "Start Subnet Scan"
                binding.btnStartScan.isEnabled = true
                binding.tvEmptyState.visibility = View.VISIBLE
                if (::hostAdapter.isInitialized) {
                    hostAdapter.submitList(emptyList())
                }
            }
            is DashboardUiState.Scanning -> {
                binding.progressBarScan.visibility = View.VISIBLE
                binding.progressBarScan.max = state.totalCount
                binding.progressBarScan.progress = state.scannedCount
                binding.tvScanProgressStatus.visibility = View.VISIBLE
                binding.tvScanProgressStatus.text = "Scanning... ${state.scannedCount} / ${state.totalCount} hosts (${state.foundHosts.size} found)"

                binding.btnStartScan.text = "Stop Scan"
                binding.btnStartScan.isEnabled = true

                binding.tvEmptyState.visibility = if (state.foundHosts.isEmpty()) View.VISIBLE else View.GONE
                if (::hostAdapter.isInitialized) {
                    hostAdapter.submitList(state.foundHosts)
                }
            }
            is DashboardUiState.Success -> {
                binding.progressBarScan.visibility = View.GONE
                binding.tvScanProgressStatus.visibility = View.VISIBLE
                binding.tvScanProgressStatus.text = "Scan finished. Found ${state.hosts.size} active hosts."

                binding.btnStartScan.text = "Start Subnet Scan"
                binding.btnStartScan.isEnabled = true

                binding.tvEmptyState.visibility = if (state.hosts.isEmpty()) View.VISIBLE else View.GONE
                if (::hostAdapter.isInitialized) {
                    hostAdapter.submitList(state.hosts)
                }
            }
            is DashboardUiState.Error -> {
                binding.progressBarScan.visibility = View.GONE
                binding.tvScanProgressStatus.visibility = View.GONE
                binding.btnStartScan.text = "Start Subnet Scan"
                binding.btnStartScan.isEnabled = true

                Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
