package com.galaxyfirm.app.features.main.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import com.galaxyfirm.app.common.ui.base.GalaxyFirmBottomSheetDialogFragment
import com.galaxyfirm.app.databinding.DialogNotificationPermissionBinding

class NotificationPermissionDialog(
    private val onPositiveButtonClicked: () -> Unit
) : GalaxyFirmBottomSheetDialogFragment<DialogNotificationPermissionBinding>() {

    override fun onCreateView(inflater: LayoutInflater) =
        DialogNotificationPermissionBinding.inflate(inflater)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setNotDraggable()

        binding!!.positiveButton.setOnClickListener {
            onPositiveButtonClicked()
            dismiss()
        }

        binding!!.negativeButton.setOnClickListener {
            dismiss()
        }
    }
}
