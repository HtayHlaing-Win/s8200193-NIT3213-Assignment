package com.vu.nit3213.details.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.vu.nit3213.databinding.FragmentDetailsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailsFragment : Fragment() {

    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!
    private val args: DetailsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val entity = args.entity

        // Build property display (all fields except description)
        val propertiesText = entity.properties.entries.joinToString("\n") { (key, value) ->
            "• ${key.replaceFirstChar { it.uppercaseChar() }}: $value"
        }
        binding.propertiesText.text = propertiesText.ifBlank { "No additional properties." }

        // Description
        binding.descriptionText.text = entity.description ?: "No description available."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
