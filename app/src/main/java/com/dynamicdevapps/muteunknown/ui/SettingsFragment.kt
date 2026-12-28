package com.dynamicdevapps.muteunknown.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.google.android.material.color.MaterialColors
import com.dynamicdevapps.muteunknown.R
import com.dynamicdevapps.muteunknown.core.CallVibrationHelper
import com.dynamicdevapps.muteunknown.data.PrefsManager
import com.dynamicdevapps.muteunknown.data.UnknownCallAction
import com.dynamicdevapps.muteunknown.databinding.FragmentSettingsBinding
import com.dynamicdevapps.muteunknown.databinding.ItemAllowlistEntryBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefs: PrefsManager
    private var suppressCallbacks = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PrefsManager(requireContext())

        setupListeners()
        refreshUi()
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    private fun setupListeners() {
        binding.btnAddAllowlist.setOnClickListener {
            val entry = binding.etAllowlistInput.text?.toString()?.trim().orEmpty()
            if (entry.isEmpty()) return@setOnClickListener
            prefs.addToAllowlist(entry)
            binding.etAllowlistInput.text?.clear()
            refreshAllowlist()
            Toast.makeText(requireContext(), "Added \"$entry\" to Allowlist", Toast.LENGTH_SHORT).show()
        }

        binding.rgUnknownAction.setOnCheckedChangeListener { _, checkedId ->
            if (suppressCallbacks) return@setOnCheckedChangeListener
            val action = when (checkedId) {
                R.id.rbActionVibrate -> UnknownCallAction.VIBRATE
                R.id.rbActionReject -> UnknownCallAction.REJECT
                else -> UnknownCallAction.MUTE
            }
            prefs.unknownCallAction = action
            if (action == UnknownCallAction.VIBRATE) {
                CallVibrationHelper.vibrateForUnknownCall(requireContext(), isTest = true)
            }
        }

        binding.btnTestVibrate.setOnClickListener {
            CallVibrationHelper.vibrateForUnknownCall(requireContext(), isTest = true)
        }

        binding.switchMutePrivate.setOnCheckedChangeListener { _, isChecked ->
            if (!suppressCallbacks) prefs.mutePrivateCallers = isChecked
        }

        binding.switchRepeatCallers.setOnCheckedChangeListener { _, isChecked ->
            if (!suppressCallbacks) prefs.allowRepeatCallers = isChecked
        }
    }

    private fun refreshUi() {
        suppressCallbacks = true
        when (prefs.unknownCallAction) {
            UnknownCallAction.MUTE -> binding.rgUnknownAction.check(R.id.rbActionMute)
            UnknownCallAction.VIBRATE -> binding.rgUnknownAction.check(R.id.rbActionVibrate)
            UnknownCallAction.REJECT -> binding.rgUnknownAction.check(R.id.rbActionReject)
        }
        binding.switchMutePrivate.isChecked = prefs.mutePrivateCallers
        binding.switchRepeatCallers.isChecked = prefs.allowRepeatCallers
        suppressCallbacks = false

        refreshAllowlist()
    }

    private fun refreshAllowlist() {
        val entries = prefs.getAllowlist().sorted()
        binding.containerAllowlist.removeAllViews()
        binding.tvAllowlistEmpty.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE

        val iconTint = MaterialColors.getColor(
            binding.root,
            com.google.android.material.R.attr.colorOnSurfaceVariant
        )

        val inflater = LayoutInflater.from(requireContext())
        for (entry in entries) {
            val rowBinding = ItemAllowlistEntryBinding.inflate(inflater, binding.containerAllowlist, false)
            rowBinding.tvAllowlistEntry.text = entry
            ImageViewCompat.setImageTintList(rowBinding.btnRemoveEntry, ColorStateList.valueOf(iconTint))
            rowBinding.btnRemoveEntry.setOnClickListener {
                prefs.removeFromAllowlist(entry)
                refreshAllowlist()
            }
            binding.containerAllowlist.addView(rowBinding.root)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
