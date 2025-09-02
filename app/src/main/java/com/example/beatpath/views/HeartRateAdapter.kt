package com.example.beatpath.views

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.beatpath.R

class HeartRateAdapter(context: Context, private val heartRates: List<String>) :
    ArrayAdapter<String>(context, R.layout.listitemheartrate, heartRates) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.listitemheartrate,
            parent, false)
        val textView = view.findViewById<TextView>(R.id.text_heart_rate_item)
        textView.text = heartRates[position]
        return view
    }
}
