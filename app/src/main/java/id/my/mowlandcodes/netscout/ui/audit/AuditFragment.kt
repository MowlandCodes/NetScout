package id.my.mowlandcodes.netscout.ui.audit

import android.content.Intent
import android.net.Uri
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
import androidx.recyclerview.widget.LinearLayoutManager
import id.my.mowlandcodes.netscout.databinding.FragmentAuditBinding
import kotlinx.coroutines.launch

class AuditFragment : Fragment() {
    private var _binding: FragmentAuditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuditViewModel by viewModels()
    private lateinit var cveAdapter: CveAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val targetIp = arguments?.getString("targetIp") ?: "127.0.0.1"
        val portNumber = arguments?.getInt("portNumber", 0) ?: 0
        val serviceName = arguments?.getString("serviceName") ?: "Unknown"

        viewModel.setTargetParams(targetIp, portNumber, serviceName)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        cveAdapter = CveAdapter { cveItem ->
            cveItem.sourceUrl?.let { url ->
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Unable to open URL", Toast.LENGTH_SHORT).show()
                }
            }
        }
        binding.rvCveResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cveAdapter
        }
    }

    private fun setupListeners() {
        binding.btnRetryAudit.setOnClickListener {
            viewModel.fetchCves(forceRefresh = true)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.targetIp.collect { ip ->
                        updateTargetHeader()
                    }
                }
                launch {
                    viewModel.portNumber.collect { port ->
                        updateTargetHeader()
                    }
                }
                launch {
                    viewModel.serviceName.collect { service ->
                        updateTargetHeader()
                    }
                }
                launch {
                    viewModel.searchKeyword.collect { keyword ->
                        updateTargetHeader()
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

    private fun updateTargetHeader() {
        val ip = viewModel.targetIp.value ?: "Unknown"
        val port = viewModel.portNumber.value
        val service = viewModel.serviceName.value ?: "Unknown"
        val keyword = viewModel.searchKeyword.value

        binding.tvTargetInfo.text = "Target: $ip:$port ($service) • Keyword: '$keyword'"
    }

    private fun renderState(state: AuditUiState) {
        when (state) {
            is AuditUiState.Initial -> {
                binding.progressBarAudit.visibility = View.GONE
                binding.tvAuditStatus.visibility = View.GONE
                binding.layoutErrorEmpty.visibility = View.GONE
                cveAdapter.submitList(emptyList())
            }
            is AuditUiState.Loading -> {
                binding.progressBarAudit.visibility = View.VISIBLE
                binding.tvAuditStatus.visibility = View.VISIBLE
                binding.tvAuditStatus.text = "Querying NVD API for '${state.keyword}'..."
                binding.layoutErrorEmpty.visibility = View.GONE
                binding.rvCveResults.visibility = View.GONE
            }
            is AuditUiState.Success -> {
                binding.progressBarAudit.visibility = View.GONE
                binding.tvAuditStatus.visibility = View.GONE

                if (state.cves.isEmpty()) {
                    binding.layoutErrorEmpty.visibility = View.VISIBLE
                    binding.tvErrorEmptyMessage.text = "No CVE findings returned for keyword '${state.keyword}'."
                    binding.rvCveResults.visibility = View.GONE
                } else {
                    binding.layoutErrorEmpty.visibility = View.GONE
                    binding.rvCveResults.visibility = View.VISIBLE
                    cveAdapter.submitList(state.cves)
                }
            }
            is AuditUiState.Error -> {
                binding.progressBarAudit.visibility = View.GONE
                binding.tvAuditStatus.visibility = View.GONE
                binding.layoutErrorEmpty.visibility = View.VISIBLE
                binding.tvErrorEmptyMessage.text = state.message
                binding.rvCveResults.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
