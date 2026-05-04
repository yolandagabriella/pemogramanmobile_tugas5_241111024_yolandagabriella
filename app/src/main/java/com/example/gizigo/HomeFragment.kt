package com.example.gizigo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.gizigo.databinding.FragmentHomeBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DatabaseHelper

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
        sessionManager = SessionManager(requireContext())
        dbHelper = DatabaseHelper(requireContext())
        
        setupUI()
        loadFoodRecommendations()
    }

    private fun setupUI() {
        val userName = sessionManager.getUserName()
        binding.tvHomeUserName.text = userName ?: "User"

        // Handle Add Food Click
        binding.llAddFood.setOnClickListener {
            showAddFoodDialog()
        }

        // Handle View All Click
        binding.tvHomeViewAll.setOnClickListener {
            showAllFoodsDialog()
        }
    }

    private fun showAddFoodDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_food, null)
        val etName = dialogView.findViewById<EditText>(R.id.etFoodName)
        val etKcal = dialogView.findViewById<EditText>(R.id.etFoodKcal)
        val etDesc = dialogView.findViewById<EditText>(R.id.etFoodDesc)

        MaterialAlertDialogBuilder(requireContext(), R.style.MaterialAlertDialog_Gizigo)
            .setTitle(getString(R.string.add_new_food))
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etName.text.toString()
                val kcalString = etKcal.text.toString()
                val desc = etDesc.text.toString()

                if (name.isNotEmpty() && kcalString.isNotEmpty()) {
                    val kcal = kcalString.toIntOrNull() ?: 0
                    val success = dbHelper.addFoodRecommendation(name, kcal, desc)
                    if (success) {
                        Toast.makeText(requireContext(), getString(R.string.food_added), Toast.LENGTH_SHORT).show()
                        loadFoodRecommendations()
                    }
                } else {
                    Toast.makeText(requireContext(), getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadFoodRecommendations() {
        binding.llRecommendedContainer.removeAllViews()
        val foods = dbHelper.getAllFoodRecommendations()
        
        if (foods.isEmpty()) {
            val emptyText = TextView(requireContext())
            emptyText.text = getString(R.string.no_food_added)
            emptyText.setTextColor(ContextCompat.getColor(requireContext(), R.color.light_green))
            binding.llRecommendedContainer.addView(emptyText)
        } else {
            foods.forEach { food ->
                val foodView = createFoodCard(food)
                binding.llRecommendedContainer.addView(foodView)
            }
        }
    }

    private fun showAllFoodsDialog() {
        val foods = dbHelper.getAllFoodRecommendations()
        if (foods.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.no_food_added), Toast.LENGTH_SHORT).show()
            return
        }

        val items = foods.map { "${it.name}\n${it.kcal} kcal • ${it.desc}" }.toTypedArray()

        MaterialAlertDialogBuilder(requireContext(), R.style.MaterialAlertDialog_Gizigo)
            .setTitle(getString(R.string.all_recommendations))
            .setItems(items, null)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun createFoodCard(food: FoodModel): View {
        val card = CardView(requireContext())
        val width = resources.getDimensionPixelSize(R.dimen.food_card_width)
        val params = LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.setMargins(0, 0, resources.getDimensionPixelSize(R.dimen.margin_16), 0)
        card.layoutParams = params
        card.radius = resources.getDimension(R.dimen.corner_radius_20)
        card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.card_bg))
        card.cardElevation = 0f

        val container = LinearLayout(requireContext())
        container.orientation = LinearLayout.VERTICAL
        card.addView(container)

        // Image placeholder
        val img = ImageView(requireContext())
        val imgHeight = resources.getDimensionPixelSize(R.dimen.food_img_height)
        val imgParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, imgHeight)
        img.layoutParams = imgParams
        img.scaleType = ImageView.ScaleType.CENTER_CROP
        img.setImageResource(android.R.drawable.ic_menu_gallery)
        container.addView(img)

        val textPadding = resources.getDimensionPixelSize(R.dimen.padding_12)
        val textContainer = LinearLayout(requireContext())
        textContainer.orientation = LinearLayout.VERTICAL
        textContainer.setPadding(textPadding, textPadding, textPadding, textPadding)
        container.addView(textContainer)

        val title = TextView(requireContext())
        title.text = food.name
        title.setTextColor(ContextCompat.getColor(requireContext(), R.color.dark_green))
        title.textSize = 14f
        title.setTypeface(null, android.graphics.Typeface.BOLD)
        textContainer.addView(title)

        val desc = TextView(requireContext())
        desc.text = "${food.kcal} kcal • ${food.desc}"
        desc.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
        desc.textSize = 11f
        textContainer.addView(desc)

        return card
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
