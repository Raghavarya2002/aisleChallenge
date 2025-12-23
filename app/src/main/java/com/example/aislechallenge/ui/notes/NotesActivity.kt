package com.example.aislechallenge.ui.notes

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.aislechallenge.R
import com.example.aislechallenge.databinding.ActivityNotesBinding
import com.example.aislechallenge.data.model.InviteProfile
import com.example.aislechallenge.data.repository.AisleRepository
import com.example.aislechallenge.ui.otp.OtpActivity

class NotesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNotesBinding
    private val viewModel: NotesViewModel by viewModels {
        NotesViewModelFactory(AisleRepository())
    }
    private var authToken: String = ""

    companion object {
        private const val MAX_PROFILES_TO_DISPLAY = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authToken = intent.getStringExtra(OtpActivity.EXTRA_AUTH_TOKEN) ?: ""
        if (authToken.isNotEmpty()) {
            viewModel.fetchNotes(authToken)
        } else {
            Toast.makeText(this, getString(R.string.auth_token_missing), Toast.LENGTH_SHORT).show()
            finish()
        }

        setupBottomNavigation()
        observeViewModel()
    }

    /** Setup bottom navigation menu */
    private fun setupBottomNavigation() {
        binding.bottomNavigation.selectedItemId = R.id.nav_notes
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_notes -> true
                else -> {
                    Toast.makeText(this, getString(R.string.item_clicked, item.title), Toast.LENGTH_SHORT).show()
                    true
                }
            }
        }
    }

    /** Observe ViewModel LiveData for notes data */
    private fun observeViewModel() {
        viewModel.notesResult.observe(this) { result ->
            result.onSuccess { note ->
                displayNotes(note)
            }.onFailure { error ->
                Toast.makeText(this, error.message ?: getString(R.string.failed_to_load_notes), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Display notes data in UI */
    private fun displayNotes(note: com.example.aislechallenge.data.model.Note) {
        note.invites?.profiles?.firstOrNull()?.let { mainProfile ->
            displayMainProfile(mainProfile)
        }

        note.likes?.profiles?.take(MAX_PROFILES_TO_DISPLAY)?.let { profiles ->
            if (profiles.isNotEmpty()) {
                displayProfile(profiles[0], binding.ivProfile1, binding.tvProfile1Name)
            }
            if (profiles.size > 1) {
                displayProfile(profiles[1], binding.ivProfile2, binding.tvProfile2Name)
            }
        }
    }

    /** Display main profile card with detailed information */
    private fun displayMainProfile(profile: InviteProfile) {
        val name = profile.general_information?.first_name ?: profile.first_name ?: ""
        val age = profile.general_information?.age
        
        val avatarUrl = profile.photos?.firstOrNull { it.selected == true }?.photo
            ?: profile.photos?.firstOrNull()?.photo
            ?: profile.avatar
        
        binding.tvMainProfileName.text = if (age != null) {
            getString(R.string.age_format, name, age)
        } else {
            name
        }
        
        avatarUrl?.let {
            binding.ivMainProfile.load(it)
        }
    }

    /** Display smaller profile card with basic information */
    private fun displayProfile(
        profile: com.example.aislechallenge.data.model.Profile,
        imageView: android.widget.ImageView,
        textView: android.widget.TextView
    ) {
        textView.text = profile.first_name ?: ""
        profile.avatar?.let { avatarUrl ->
            imageView.load(avatarUrl)
        }
    }
}

class NotesViewModelFactory(private val repository: AisleRepository) :
    ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

