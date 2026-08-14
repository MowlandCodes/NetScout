package id.my.mowlandcodes.netscout.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import id.my.mowlandcodes.netscout.data.local.model.ScanSessionWithDetails
import id.my.mowlandcodes.netscout.databinding.FragmentHistoryBinding
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryViewModel by viewModels()
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter(
            onEditNoteClicked = { sessionItem ->
                showNoteDialog(sessionItem)
            },
            onDeleteClicked = { sessionItem ->
                showDeleteConfirmationDialog(sessionItem)
            }
        )
        binding.rvHistorySessions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.sessions.collect { list ->
                    if (list.isEmpty()) {
                        binding.layoutEmptyHistory.visibility = View.VISIBLE
                        binding.rvHistorySessions.visibility = View.GONE
                    } else {
                        binding.layoutEmptyHistory.visibility = View.GONE
                        binding.rvHistorySessions.visibility = View.VISIBLE
                        historyAdapter.submitList(list)
                    }
                }
            }
        }
    }

    private fun showNoteDialog(item: ScanSessionWithDetails) {
        val existingNote = item.notes.firstOrNull()
        val input = EditText(requireContext()).apply {
            hint = "Enter remediation or audit note..."
            setText(existingNote?.note ?: "")
            setSelection(text.length)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Audit Remediation Note")
            .setMessage("Target: ${item.session.target}")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val text = input.text.toString().trim()
                viewModel.saveOrUpdateNote(
                    sessionId = item.session.id,
                    existingNoteId = existingNote?.id,
                    noteText = text
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmationDialog(item: ScanSessionWithDetails) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Audit Session")
            .setMessage("Are you sure you want to delete the scan session for '${item.session.target}'?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteSession(item.session.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
