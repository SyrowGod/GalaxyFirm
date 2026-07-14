package com.galaxyfirm.app.features.settings.backuprestore

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.galaxyfirm.app.GalaxyFirm
import com.galaxyfirm.app.R
import com.galaxyfirm.app.common.ui.base.GalaxyFirmActivity
import com.galaxyfirm.app.data.model.local.BackupRestoreItem
import com.galaxyfirm.app.databinding.ActivityBookmarkBackupRestoreBinding
import com.galaxyfirm.app.features.bookmark.viewmodel.BookmarkViewModel
import com.galaxyfirm.app.features.bookmark.viewmodel.BookmarkViewModelFactory
import com.galaxyfirm.app.features.bookmark.viewmodel.CategoryViewModel
import com.galaxyfirm.app.features.bookmark.viewmodel.CategoryViewModelFactory
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BackupRestoreActivity : GalaxyFirmActivity<ActivityBookmarkBackupRestoreBinding>() {

    private val bookmarkViewModel by viewModels<BookmarkViewModel> {
        BookmarkViewModelFactory(
            (application as GalaxyFirm).repositoryProvider.getBCRepository(),
            (application as GalaxyFirm).repositoryProvider.getSettingsRepository()
        )
    }
    private val categoryViewModel by viewModels<CategoryViewModel> {
        CategoryViewModelFactory(
            getString(R.string.category_all),
            (application as GalaxyFirm).repositoryProvider.getBCRepository()
        )
    }

    private val startBackup =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.also { uri ->
                    backup(uri.data!!)
                }
            }
        }

    private val startRestore =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.also { uri ->
                    restore(uri.data!!)
                }
            }
        }

    private lateinit var json: Json

    override fun createBinding() = ActivityBookmarkBackupRestoreBinding.inflate(layoutInflater)

    override fun setContentInset() {
        setBottomInset(binding.imageDeviceLine)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initToolbar(binding.toolbar, "")

        json = Json {
            encodeDefaults = true
            ignoreUnknownKeys = true
        }

        binding.backupButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            val date = SimpleDateFormat("yyyyMMdd", Locale.KOREAN).format(calendar.time)

            startBackup.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "GalaxyFirm_backup_${date}.json")
            })
        }

        binding.restoreButton.setOnClickListener {
            startRestore.launch(Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
            })
        }
    }

    private fun backup(uri: Uri) {
        lifecycleScope.launch {
            val backupItem = BackupRestoreItem()

            backupItem.bookmarkList = bookmarkViewModel.getAllBookmarkList()
            backupItem.categoryList = categoryViewModel.getAllCategoryList()

            val backupJson = json.encodeToString(backupItem)
            contentResolver.openOutputStream(uri)?.use { outputStream ->
                BufferedWriter(OutputStreamWriter(outputStream)).use { reader ->
                    reader.write(backupJson)
                }
            }

            Toast.makeText(
                this@BackupRestoreActivity, getString(R.string.backup_toast), Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }

    private fun restore(uri: Uri) {
        val stringBuilder = StringBuilder()

        contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    stringBuilder.append(line)
                    line = reader.readLine()
                }
            }
        }

        val restoreItem = json.decodeFromString<BackupRestoreItem>(stringBuilder.toString())

        for (element in restoreItem.bookmarkList) {
            bookmarkViewModel.addBookmark(
                element.name,
                element.model,
                element.csc,
                element.category
            )
        }

        for (element in restoreItem.categoryList) {
            categoryViewModel.addCategory(element.name)
        }

        Toast.makeText(this, getString(R.string.restore_toast), Toast.LENGTH_SHORT).show()
        finish()
    }
}
