package com.dynamicdevapps.muteunknown.ui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.dynamicdevapps.muteunknown.data.ActivityEvent
import com.dynamicdevapps.muteunknown.data.PrefsManager
import com.dynamicdevapps.muteunknown.databinding.FragmentActivityBinding

class ActivityLogFragment : Fragment() {

    private var _binding: FragmentActivityBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefs: PrefsManager
    private lateinit var adapter: ActivityEventAdapter

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        if (isAdded && _binding != null) {
            requireActivity().runOnUiThread { refreshLog() }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActivityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PrefsManager(requireContext())

        adapter = ActivityEventAdapter { event -> showEventActions(event) }
        binding.rvActivity.layoutManager = LinearLayoutManager(requireContext())
        binding.rvActivity.adapter = adapter

        binding.btnClearLog.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Clear Call Log?")
                .setMessage("This removes the history of screened calls from Mute Unknown.")
                .setPositiveButton("Clear") { _, _ ->
                    prefs.clearActivityLog()
                    refreshLog()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        refreshLog()
    }

    override fun onResume() {
        super.onResume()
        prefs.registerListener(prefsListener)
        refreshLog()
    }

    override fun onPause() {
        prefs.unregisterListener(prefsListener)
        super.onPause()
    }

    private fun refreshLog() {
        val log = prefs.getActivityLog()
        adapter.submitList(log)
        binding.tvActivityCount.text = "${log.size} recent call${if (log.size == 1) "" else "s"}"
        binding.layoutEmpty.visibility = if (log.isEmpty()) View.VISIBLE else View.GONE
        binding.rvActivity.visibility = if (log.isEmpty()) View.GONE else View.VISIBLE
        binding.btnClearLog.isEnabled = log.isNotEmpty()
    }

    private fun showEventActions(event: ActivityEvent) {
        val ctx = requireContext()
        val number = event.rawNumber ?: return

        val options = arrayOf(
            "Always Allow $number (Add to Allowlist)",
            "Save $number to Contacts"
        )

        MaterialAlertDialogBuilder(ctx)
            .setTitle(event.callerDisplay)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        prefs.addToAllowlist(number)
                        Toast.makeText(ctx, "Added $number to Always Allow list", Toast.LENGTH_SHORT).show()
                    }
                    1 -> {
                        val intent = Intent(ContactsContract.Intents.Insert.ACTION).apply {
                            type = ContactsContract.RawContacts.CONTENT_TYPE
                            putExtra(ContactsContract.Intents.Insert.PHONE, number)
                        }
                        try {
                            startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(ctx, "No Contacts app available.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
