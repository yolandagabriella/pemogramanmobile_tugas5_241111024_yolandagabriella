package com.example.gizigo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.gizigo.databinding.FragmentWorkoutBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class WorkoutFragment : Fragment() {
    private var _binding: FragmentWorkoutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWorkoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnStartWorkout.setOnClickListener {
            showWorkoutDetail(
                "20 min Fat Burn",
                "• Jumping Jacks (2 menit)\n" +
                        "• High Knees (2 menit)\n" +
                        "• Mountain Climbers (3 menit)\n" +
                        "• Burpees (2 menit)\n" +
                        "• Istirahat (1 menit)\n" +
                        "• Ulangi 2 kali untuk hasil maksimal!"
            )
        }

        binding.itemCore.setOnClickListener {
            showWorkoutDetail(
                "10 min Core",
                "• Plank (1 menit)\n" +
                        "• Sit-ups (2 menit)\n" +
                        "• Bicycle Crunches (2 menit)\n" +
                        "• Leg Raises (2 menit)\n" +
                        "• Russian Twists (2 menit)\n" +
                        "• Plank penutup (1 menit)"
            )
        }

        binding.itemStretching.setOnClickListener {
            showWorkoutDetail(
                "Stretching",
                "• Neck Stretch (1 menit)\n" +
                        "• Shoulder Rolls (1 menit)\n" +
                        "• Forward Fold (2 menit)\n" +
                        "• Cobra Stretch (2 menit)\n" +
                        "• Child's Pose (3 menit)\n" +
                        "Lakukan dengan napas yang teratur."
            )
        }
    }

    private fun showWorkoutDetail(title: String, instructions: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setMessage(instructions)
            .setPositiveButton("Mulai Sekarang") { dialog, _ ->
                dialog.dismiss()
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
