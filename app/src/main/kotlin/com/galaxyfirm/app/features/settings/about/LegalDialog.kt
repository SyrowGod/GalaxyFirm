package com.galaxyfirm.app.features.settings.about

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import com.galaxyfirm.app.common.ui.base.GalaxyFirmBottomSheetDialogFragment
import com.galaxyfirm.app.databinding.DialogLegalBinding

class LegalDialog : GalaxyFirmBottomSheetDialogFragment<DialogLegalBinding>() {

    override fun onCreateView(inflater: LayoutInflater) = DialogLegalBinding.inflate(inflater)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding!!.ok.setOnClickListener {
            dismiss()
        }
    }
}