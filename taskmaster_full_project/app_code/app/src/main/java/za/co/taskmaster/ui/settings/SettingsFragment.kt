package za.co.taskmaster.ui.settings

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import za.co.taskmaster.databinding.FragmentSettingsBinding
import java.util.Locale
import android.widget.Toast

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefs: android.content.SharedPreferences

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = requireContext().getSharedPreferences("task_prefs", Context.MODE_PRIVATE)

        val bioSwitch = view.findViewById<SwitchCompat>(za.co.taskmaster.R.id.switch_biometrics)
        bioSwitch.isChecked = prefs.getBoolean("biometrics_enabled", false)
        bioSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("biometrics_enabled", isChecked).apply()
            Toast.makeText(requireContext(), if (isChecked) "Biometrics enabled" else "Biometrics disabled", Toast.LENGTH_SHORT).show()
        }

        val languages = listOf("en" to "English", "af" to "Afrikaans")
        val spinner = view.findViewById<Spinner>(za.co.taskmaster.R.id.sp_language)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, languages.map { it.second })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val current = prefs.getString("app_language","en") ?: "en"
        val index = languages.indexOfFirst { it.first == current }
        if (index >= 0) spinner.setSelection(index)

        spinner.setOnItemSelectedListener(object: android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: View?, position: Int, id: Long) {
                val langCode = languages[position].first
                if (langCode != prefs.getString("app_language","en")) {
                    prefs.edit().putString("app_language", langCode).apply()
                    setLocale(langCode)
                    Toast.makeText(requireContext(), "Language set to ${languages[position].second}", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        })
    }

    private fun setLocale(langCode: String) {
        val locale = Locale(langCode)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        requireActivity().apply {
            @Suppress("DEPRECATION")
            resources.updateConfiguration(config, resources.displayMetrics)
            recreate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
