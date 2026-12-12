package com.aihub.app
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
class MainActivity : Activity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor = Color.rgb(22,16,48)
  val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_HORIZONTAL; setPadding(24,32,24,24); setBackgroundColor(Color.rgb(22,16,48)) }
  root.addView(TextView(this).apply { text="✦ AI HUB"; textSize=32f; gravity=Gravity.CENTER; setTextColor(Color.WHITE) }, ViewGroup.LayoutParams.MATCH_PARENT,72)
  root.addView(TextView(this).apply { text="Create something amazing"; textSize=16f; gravity=Gravity.CENTER; setTextColor(Color.LTGRAY) }, ViewGroup.LayoutParams.MATCH_PARENT,48)
  val prompt=EditText(this).apply { hint="Describe what you want to create..."; minLines=4; gravity=Gravity.TOP; setPadding(16,16,16,16); setBackgroundColor(Color.WHITE) }
  val pp=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,150); pp.topMargin=24; root.addView(prompt,pp)
  var mode="Image"
  val modes=LinearLayout(this).apply { gravity=Gravity.CENTER }
  for (m in listOf("Image","Video")) modes.addView(Button(this).apply { text=m; setOnClickListener { mode=m; Toast.makeText(this@MainActivity,"$m mode selected",Toast.LENGTH_SHORT).show() } })
  root.addView(modes)
  root.addView(Button(this).apply { text="Generate"; setOnClickListener { Toast.makeText(this@MainActivity,"AI provider connection is the next step.",Toast.LENGTH_LONG).show() } }, ViewGroup.LayoutParams.MATCH_PARENT,60)
  root.addView(TextView(this).apply { text="Generated creations will appear here after an AI service is connected.\n\nStarter build: media generation is not connected yet."; gravity=Gravity.CENTER; setTextColor(Color.LTGRAY); textSize=13f }, ViewGroup.LayoutParams.MATCH_PARENT,140)
  setContentView(root)
 }
}
