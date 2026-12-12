package com.aihub.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var prompt: EditText
    private lateinit var status: TextView
    private lateinit var preview: ImageView
    private lateinit var galleryList: LinearLayout
    private var mode = "Image"
    private val purple = Color.rgb(112, 82, 220)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(22, 16, 48)
        window.navigationBarColor = Color.rgb(22, 16, 48)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(22, 16, 48))
        }
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 24, 22, 28)
        }
        root.addView(TextView(this).apply {
            text = "✦ AI HUB"; textSize = 32f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); setTypeface(null, android.graphics.Typeface.BOLD)
        }, match(76))
        root.addView(TextView(this).apply {
            text = "Create something amazing"; textSize = 16f
            gravity = Gravity.CENTER; setTextColor(Color.LTGRAY)
        }, match(42))
        root.addView(sectionTitle("Create"))
        prompt = EditText(this).apply {
            hint = "Describe what you want to create..."; minLines = 4
            gravity = Gravity.TOP; textSize = 16f; setPadding(16, 16, 16, 16)
            setTextColor(Color.BLACK); setHintTextColor(Color.DKGRAY); setBackgroundColor(Color.WHITE)
        }
        root.addView(prompt, match(142).apply { topMargin = 10 })

        val modeRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        val imageButton = modeButton("Image")
        val videoButton = modeButton("Video")
        imageButton.setOnClickListener { selectMode("Image", imageButton, videoButton) }
        videoButton.setOnClickListener { selectMode("Video", imageButton, videoButton) }
        modeRow.addView(imageButton, LinearLayout.LayoutParams(0, 52, 1f).apply { marginEnd = 6 })
        modeRow.addView(videoButton, LinearLayout.LayoutParams(0, 52, 1f).apply { marginStart = 6 })
        root.addView(modeRow, match(58).apply { topMargin = 12 })

        root.addView(actionButton("Choose Image") { openImagePicker() }, match(56).apply { topMargin = 10 })

        preview = ImageView(this).apply {
            visibility = android.view.View.GONE
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.rgb(38, 32, 65))
            contentDescription = "Selected image preview"
        }
        root.addView(preview, match(260).apply { topMargin = 8 })

        root.addView(actionButton("Generate") {
            val description = prompt.text.toString().trim()
            status.text = if (description.isEmpty()) "Please enter a prompt first."
            else "$mode generation is not connected yet. Your prompt is ready; an AI provider still needs to be connected."
        }, match(58).apply { topMargin = 14 })

        status = TextView(this).apply {
            text = "AI generation service is not connected yet."
            textSize = 13f; gravity = Gravity.CENTER; setTextColor(Color.LTGRAY)
            setPadding(10, 14, 10, 14)
        }
        root.addView(status, match(76))
        root.addView(sectionTitle("My Gallery"))
        root.addView(TextView(this).apply {
            text = "Images you choose on this device will appear here."
            textSize = 13f; setTextColor(Color.LTGRAY)
        }, match(38))
        galleryList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(galleryList, match(ViewGroup.LayoutParams.WRAP_CONTENT))
        loadGallery()

        scroll.addView(root)
        page.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(page)
    }

    private fun match(height: Int) = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height)

    private fun sectionTitle(label: String) = TextView(this).apply {
        text = label; textSize = 20f; setTextColor(Color.WHITE)
        setTypeface(null, android.graphics.Typeface.BOLD)
        gravity = Gravity.START or Gravity.CENTER_VERTICAL
    }

    private fun actionButton(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 16f
        includeFontPadding = false
        minHeight = 0
        minimumHeight = 0
        minWidth = 0
        minimumWidth = 0
        setPadding(16, 12, 16, 12)
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(purple)
        stateListAnimator = null
        setOnClickListener { onClick() }
    }

    private fun modeButton(label: String) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 15f
        includeFontPadding = false
        minHeight = 0
        minimumHeight = 0
        minWidth = 0
        minimumWidth = 0
        setPadding(10, 10, 10, 10)
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(
            if (label == mode) purple else Color.rgb(55, 48, 82)
        )
        stateListAnimator = null
    }

    private fun selectMode(value: String, imageButton: Button, videoButton: Button) {
        mode = value
        imageButton.backgroundTintList = android.content.res.ColorStateList.valueOf(if (mode == "Image") purple else Color.rgb(55, 48, 82))
        videoButton.backgroundTintList = android.content.res.ColorStateList.valueOf(if (mode == "Video") purple else Color.rgb(55, 48, 82))
        status.text = if (mode == "Video") "Video mode selected. Choose an image to prepare an image-to-video prompt."
        else "Image mode selected. Describe the image you want to create."
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        startActivityForResult(intent, 101)
    }

    private fun decodeSelectedImage(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= 28) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.isMutableRequired = false
                    decoder.setTargetSize(
                        minOf(info.size.width, 1600),
                        (info.size.height.toFloat() * minOf(info.size.width, 1600) / info.size.width).toInt().coerceAtLeast(1)
                    )
                }
            } else {
                contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            }
        } catch (_: Exception) {
            null
        }
    }

    @Deprecated("Deprecated by Android; retained for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 101 || resultCode != RESULT_OK) return
        val uri = data?.data
        if (uri == null) {
            status.text = "No image was returned. Please choose again."
            return
        }
        status.text = "Loading selected image..."
        val bitmap = decodeSelectedImage(uri)
        if (bitmap == null) {
            status.text = "Could not preview this image format. Please try a JPG or PNG."
            return
        }
        preview.setImageBitmap(bitmap)
        preview.visibility = android.view.View.VISIBLE
        try {
            val folder = File(filesDir, "gallery").apply { mkdirs() }
            val file = File(folder, "AIHUB_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
            }
            status.text = "Image preview loaded and saved to My Gallery."
            addGalleryItem(file)
        } catch (_: Exception) {
            status.text = "Image preview loaded, but could not save it to My Gallery."
        }
    }

    private fun loadGallery() {
        val folder = File(filesDir, "gallery")
        val files = folder.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
        files.forEach { addGalleryItem(it) }
    }

    private fun addGalleryItem(file: File) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 8, 12, 8); setBackgroundColor(Color.rgb(38, 32, 65))
        }
        item.addView(TextView(this).apply {
            text = file.name; textSize = 13f; setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        item.addView(Button(this).apply {
            text = "View"; isAllCaps = false
            setOnClickListener {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                if (bitmap != null) {
                    preview.setImageBitmap(bitmap); preview.visibility = android.view.View.VISIBLE
                    status.text = "Viewing ${file.name}"
                } else status.text = "Could not open this saved image."
            }
        })
        galleryList.addView(item, match(64).apply { topMargin = 6 })
    }
}
