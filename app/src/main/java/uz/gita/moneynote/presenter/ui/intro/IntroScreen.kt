package uz.gita.moneynote.presenter.ui.intro

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import dev.androidbroadcast.vbpd.viewBinding
import uz.gita.moneynote.R
import uz.gita.moneynote.databinding.IntroScreenBinding

class IntroScreen: Fragment(R.layout.intro_screen) {
    private val binding by viewBinding(IntroScreenBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnStart.setOnClickListener {
            findNavController().navigate(
                R.id.action_introScreen_to_loginScreen
            )
        }
    }
}