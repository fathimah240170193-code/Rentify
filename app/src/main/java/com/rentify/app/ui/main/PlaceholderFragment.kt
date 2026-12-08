package com.rentify.app.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.rentify.app.databinding.FragmentPlaceholderBinding

class PlaceholderFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        val b = FragmentPlaceholderBinding.inflate(i, c, false)
        b.tvTitle.setText(requireArguments().getInt("title"))
        return b.root
    }

    companion object {
        fun newInstance(titleRes: Int) = PlaceholderFragment().apply { arguments = Bundle().apply { putInt("title", titleRes) } }
    }
}
