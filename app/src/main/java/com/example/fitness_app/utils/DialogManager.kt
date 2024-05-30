package com.utils

import android.app.AlertDialog
import android.content.Context
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import com.example.fitness_app.R
import com.example.fitness_app.databinding.WeightDialogBinding


object DialogManager {
    fun showDialog(context: Context, mId: Int, listener: Listener) {
        val builder =
            AlertDialog.Builder(ContextThemeWrapper(context, R.style.AlertDialog_AppCompat))
        var dialog: AlertDialog? = null
        builder.setTitle(R.string.alert)
        builder.setMessage(mId)
        builder.setPositiveButton(R.string.reset) { _, _ ->
            listener.onClick()
            dialog?.dismiss()
        }
        builder.setNegativeButton(R.string.back) { _, _ ->
            dialog?.dismiss()
        }
        dialog = builder.create()
        dialog.show()
    }

    fun showWeightDialog(context: Context, listener: WeightListener, weight: String = "") {
        val builder = AlertDialog.Builder(context)
        var dialog = builder.create()
        val binding = WeightDialogBinding.inflate(LayoutInflater.from(context))
        dialog.setView(binding.root)

        binding.apply {
            edWeight.setText(weight)
            bCancel.setOnClickListener {
                dialog.dismiss()
            }
            bSave.setOnClickListener {
                listener.onClick(edWeight.text.toString())
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    interface Listener {
        fun onClick()
    }

    interface WeightListener {
        fun onClick(weight: String)
    }
}