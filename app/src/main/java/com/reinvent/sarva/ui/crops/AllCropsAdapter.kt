package com.reinvent.sarva.ui.crops

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.reinvent.sarva.R
import java.util.Locale

class AllCropsAdapter(
    private val cropsList: List<String>,           // e.g., ["Apple", "Tomato", ...]
    private val myCrops: Set<String>,              // saved as English keys
    private val languageCode: String,
    private val onCropSelected: (String) -> Unit   // returns English crop name
) : RecyclerView.Adapter<AllCropsAdapter.AllCropsViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllCropsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_crop, parent, false)
        return AllCropsViewHolder(view)
    }

    override fun onBindViewHolder(holder: AllCropsViewHolder, position: Int) {
        val englishCropName = cropsList[position]
        holder.bind(englishCropName, myCrops.contains(englishCropName), languageCode, onCropSelected)
    }

    override fun getItemCount(): Int = cropsList.size

    class AllCropsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cropTextView: TextView = itemView.findViewById(R.id.crop_name)

        fun bind(
            englishCropName: String,
            isAdded: Boolean,
            languageCode: String,
            onCropSelected: (String) -> Unit
        ) {
            // Show localized name
            val context = itemView.context
            val localized = getLocalizedCropName(context, englishCropName)
            cropTextView.text = localized

            // Green highlight if already added
            cropTextView.setBackgroundColor(if (isAdded) Color.GREEN else Color.WHITE)

            // But on selection, return original English name
            itemView.setOnClickListener {
                onCropSelected(englishCropName)
            }
        }

        private fun getLocalizedCropName(context: Context, cropKey: String): String {
            val res = context.resources
            val pkg = context.packageName
            val key = "crop_${cropKey.lowercase()}"
            val stringId = res.getIdentifier(key, "string", pkg)
            return if (stringId != 0) res.getString(stringId) else cropKey
        }
    }
}
