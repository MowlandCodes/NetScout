package id.my.mowlandcodes.netscout.ui.portscan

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
import id.my.mowlandcodes.netscout.data.scanner.PortStatus
import id.my.mowlandcodes.netscout.databinding.FragmentPortScanBinding
import kotlinx.coroutines.launch

class PortScanFragment : Fragment() {
    private var _binding: FragmentPortScanBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PortScanViewModel by viewModels()
    private lateinit var portAdapter: PortAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPortScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val targetIpArg = arguments?.getString("targetIp") ?: "127.0.0.1"
        viewModel.setTargetIp(targetIpArg)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        portAdapter = PortAdapter { portResult ->
            val bundle = Bundle().apply {
                putString("serviceName", portResult.serviceName)
                putInt("portNumber", portResult.port)
                putString("targetIp", viewModel.targetIp.value)
            }
            findNavController().navigate(R.id.action_global_auditFragment, bundle)
        }
        binding.rvPortResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = portAdapter
        }
    }

    private fun setupListeners() {
        binding.btnRescanPorts.setOnClickListener {
            viewModel.startScan()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.targetIp.collect { ip ->
                        binding.tvTargetIpInfo.text = "Target IP: ${ip ?: "Unknown"}"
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

    private fun renderState(state: PortScanUiState) {
        when (state) {
            is PortScanUiState.Initial -> {
                binding.progressBarPortScan.visibility = View.GONE
                binding.tvPortScanProgressStatus.visibility = View.GONE
                binding.btnRescanPorts.isEnabled = true
                portAdapter.submitList(emptyList())
            }
            is PortScanUiState.Scanning -> {
                binding.progressBarPortScan.visibility = View.VISIBLE
                binding.progressBarPortScan.max = state.totalCount
                binding.progressBarPortScan.progress = state.scannedCount
                binding.tvPortScanProgressStatus.visibility = View.VISIBLE
                binding.tvPortScanProgressStatus.text = "Probing target ports... ${state.scannedCount} / ${state.totalCount}"

                binding.btnRescanPorts.isEnabled = false
                portAdapter.submitList(state.currentResults)
            }
            is PortScanUiState.Success -> {
                binding.progressBarPortScan.visibility = View.GONE
                binding.tvPortScanProgressStatus.visibility = View.VISIBLE
                val openCount = state.results.count { it.status == PortStatus.OPEN }
                binding.tvPortScanProgressStatus.text = "Port scan complete. $openCount / ${state.results.size} ports open."

                binding.btnRescanPorts.isEnabled = true
                portAdapter.submitList(state.results)
            }
            is PortScanUiState.Error -> {
                binding.progressBarPortScan.visibility = View.GONE
                binding.tvPortScanProgressStatus.visibility = View.GONE
                binding.btnRescanPorts.isEnabled = true

                Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
