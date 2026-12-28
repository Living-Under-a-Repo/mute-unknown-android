package com.dynamicdevapps.muteunknown.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.dynamicdevapps.muteunknown.R
import com.dynamicdevapps.muteunknown.core.CallVibrationHelper
import com.dynamicdevapps.muteunknown.core.ContactLookupHelper
import com.dynamicdevapps.muteunknown.core.SetupStatusHelper
import com.dynamicdevapps.muteunknown.data.PrefsManager
import com.dynamicdevapps.muteunknown.data.UnknownCallAction
import com.dynamicdevapps.muteunknown.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefs: PrefsManager
    private var suppressCallbacks = false

    private val requestContactsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(
                    requireContext(),
                    "Contacts permission is required to recognize known callers.",
                    Toast.LENGTH_LONG
                ).show()
            }
            refreshUi()
        }

    private val requestCallScreeningRoleLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            refreshUi()
        }

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        if (isAdded && _binding != null) {
            requireActivity().runOnUiThread { refreshUi() }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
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
        prefs.registerListener(prefsListener)
        refreshUi()
    }

    override fun onPause() {
        prefs.unregisterListener(prefsListener)
        super.onPause()
    }

    private fun setupListeners() {
        binding.switchMaster.setOnCheckedChangeListener { _, isChecked ->
            if (suppressCallbacks) return@setOnCheckedChangeListener
            prefs.isMasterEnabled = isChecked
            refreshUi()
        }

        binding.toggleUnknownAction.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (suppressCallbacks || !isChecked) return@addOnButtonCheckedListener
            val action = when (checkedId) {
                R.id.btnActionVibrate -> UnknownCallAction.VIBRATE
                R.id.btnActionReject -> UnknownCallAction.REJECT
                else -> UnknownCallAction.MUTE
            }
            prefs.unknownCallAction = action
            if (action == UnknownCallAction.VIBRATE) {
                CallVibrationHelper.vibrateForUnknownCall(requireContext(), isTest = true)
            }
            refreshUi()
        }

        binding.btnStepContacts.setOnClickListener {
            requestContactsLauncher.launch(Manifest.permission.READ_CONTACTS)
        }

        binding.btnStepCallScreening.setOnClickListener {
            val roleManager =
                requireContext().getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                requestCallScreeningRoleLauncher.launch(intent)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Call Screening role is not available on this device.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        binding.btnCheckNumber.setOnClickListener {
            runFilterTest()
        }
    }

    private fun runFilterTest() {
        val query = binding.etTestInput.text?.toString()?.trim().orEmpty()
        if (query.isEmpty()) {
            binding.tvTestResult.visibility = View.GONE
            return
        }

        val result = ContactLookupHelper.evaluateCaller(
            context = requireContext(),
            rawNumber = query,
            allowlist = prefs.getAllowlist()
        )

        binding.tvTestResult.visibility = View.VISIBLE
        if (result.isAllowed) {
            binding.tvTestResult.text =
                "ALLOWED (${result.reason}): \"${result.displayName}\" — incoming calls will ring normally."
            binding.tvTestResult.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.status_active_fg)
            )
        } else {
            val (label, outcome, colorRes) = when (prefs.unknownCallAction) {
                UnknownCallAction.VIBRATE -> Triple(
                    "VIBRATE",
                    "incoming calls would vibrate silently (no ringtone).",
                    R.color.badge_vibrated_fg
                )
                UnknownCallAction.REJECT -> Triple(
                    "REJECT",
                    "incoming calls would be sent straight to voicemail.",
                    R.color.badge_muted_fg
                )
                UnknownCallAction.MUTE -> Triple(
                    "MUTED",
                    "incoming calls would be completely silenced.",
                    R.color.badge_muted_fg
                )
            }
            binding.tvTestResult.text = "$label (${result.reason}): \"$query\" — $outcome"
            binding.tvTestResult.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
        }
    }

    private fun refreshUi() {
        val ctx = requireContext()
        val actionMode = prefs.unknownCallAction

        suppressCallbacks = true
        binding.switchMaster.isChecked = prefs.isMasterEnabled
        val targetToggleId = when (actionMode) {
            UnknownCallAction.VIBRATE -> R.id.btnActionVibrate
            UnknownCallAction.REJECT -> R.id.btnActionReject
            UnknownCallAction.MUTE -> R.id.btnActionMute
        }
        if (binding.toggleUnknownAction.checkedButtonId != targetToggleId) {
            binding.toggleUnknownAction.check(targetToggleId)
        }
        suppressCallbacks = false

        binding.tvActionModeDesc.setText(
            when (actionMode) {
                UnknownCallAction.VIBRATE -> R.string.action_vibrate_desc
                UnknownCallAction.REJECT -> R.string.action_reject_desc
                UnknownCallAction.MUTE -> R.string.action_mute_desc
            }
        )

        val setupComplete = SetupStatusHelper.isSetupComplete(ctx)
        when {
            !prefs.isMasterEnabled -> {
                applyStatusBanner(
                    bgRes = R.color.status_paused_bg,
                    fgRes = R.color.status_paused_fg,
                    iconRes = R.drawable.ic_shield_alert,
                    titleRes = R.string.status_paused_title,
                    descRes = R.string.status_paused_desc
                )
            }
            !setupComplete -> {
                applyStatusBanner(
                    bgRes = R.color.status_warning_bg,
                    fgRes = R.color.status_warning_fg,
                    iconRes = R.drawable.ic_shield_alert,
                    titleRes = R.string.status_setup_title,
                    descRes = R.string.status_setup_desc
                )
            }
            else -> {
                val activeDescRes = when (actionMode) {
                    UnknownCallAction.VIBRATE -> R.string.status_active_desc_vibrate
                    UnknownCallAction.REJECT -> R.string.status_active_desc_reject
                    UnknownCallAction.MUTE -> R.string.status_active_desc_mute
                }
                applyStatusBanner(
                    bgRes = R.color.status_active_bg,
                    fgRes = R.color.status_active_fg,
                    iconRes = R.drawable.ic_shield_check,
                    titleRes = R.string.status_active_title,
                    descRes = activeDescRes
                )
            }
        }

        val stats = prefs.getTodayStats()
        binding.tvStatCallsMuted.text = stats.callsMuted.toString()
        binding.tvStatCallsAllowed.text = stats.callsAllowed.toString()

        updateStepRow(
            binding.ivStepContacts,
            binding.btnStepContacts,
            SetupStatusHelper.hasContactsPermission(ctx)
        )
        updateStepRow(
            binding.ivStepCallScreening,
            binding.btnStepCallScreening,
            SetupStatusHelper.hasCallScreeningRole(ctx)
        )
    }

    private fun applyStatusBanner(
        bgRes: Int,
        fgRes: Int,
        iconRes: Int,
        titleRes: Int,
        descRes: Int
    ) {
        val ctx = requireContext()
        val bg = ContextCompat.getColor(ctx, bgRes)
        val fg = ContextCompat.getColor(ctx, fgRes)
        binding.cardMasterStatus.setCardBackgroundColor(bg)
        binding.ivStatusIcon.setImageResource(iconRes)
        ImageViewCompat.setImageTintList(binding.ivStatusIcon, ColorStateList.valueOf(fg))
        binding.tvStatusTitle.setText(titleRes)
        binding.tvStatusTitle.setTextColor(fg)
        binding.tvStatusDesc.setText(descRes)
        binding.tvStatusDesc.setTextColor(fg)
    }

    private fun updateStepRow(
        iconView: ImageView,
        button: MaterialButton,
        isDone: Boolean
    ) {
        val ctx = requireContext()
        iconView.setImageResource(if (isDone) R.drawable.ic_check_circle else R.drawable.ic_error_outline)
        val tintColor = ContextCompat.getColor(
            ctx,
            if (isDone) R.color.status_active_fg else R.color.status_warning_fg
        )
        ImageViewCompat.setImageTintList(iconView, ColorStateList.valueOf(tintColor))
        button.text = if (isDone) getString(R.string.btn_done) else getString(R.string.btn_grant)
        button.isEnabled = !isDone
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
