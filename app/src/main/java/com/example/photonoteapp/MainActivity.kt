package com.example.photonoteapp

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.photonoteapp.adapter.UserAdapter
import com.example.photonoteapp.databinding.ActivityMainBinding
import com.example.photonoteapp.db.MyDbHelper
import com.example.photonoteapp.models.User
import com.example.photonoteapp.models.Yordamchi
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "MainActivity"

class MainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }

    lateinit var myDbHelper: MyDbHelper
    private lateinit var photoUri: Uri
    private var currentImagePath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        // ImageView bosilganda dialog chiqadi
        binding.myContext.setOnClickListener {
            showImageSourceDialog()
        }

        // Button bosilganda saqlash
        binding.btnSave.setOnClickListener {
            if (Yordamchi.file != null && binding.name.text.isNotEmpty()) {
                val user = User(
                    0,
                    binding.name.text.toString(),
                    Yordamchi.file.toString()
                )
                myDbHelper.addUser(user)
                Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
                onResume()

                // FORMANI TOZALASH

                binding.myContext.setImageResource(R.drawable.ic_image)
                binding.name.text.clear()
                Yordamchi.file = null

            } else {
                Toast.makeText(this, "Iltimos ismingiz va rasmingizni kiriting", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        myDbHelper = MyDbHelper(this)
        binding.rv.layoutManager = LinearLayoutManager(this)
        binding.rv.adapter = UserAdapter(myDbHelper.getUser())
    }

    // -------- GALERIYA -----------
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) {
        it ?: return@registerForActivityResult
        binding.myContext.setImageURI(it)
        Log.d(TAG, "Gallery URI: $it")

        val inputStream = contentResolver?.openInputStream(it)
        val file = File(filesDir, "image${System.currentTimeMillis()}.jpg")
        val fileOutputStream = FileOutputStream(file)
        inputStream?.copyTo(fileOutputStream)
        inputStream?.close()
        fileOutputStream.close()

        Yordamchi.file = file.absolutePath.toUri()
    }

    // -------- CAMERA -----------
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        if (it) {
            binding.myContext.setImageURI(photoUri)
            Log.d(TAG, "Camera URI: $photoUri")
            Yordamchi.file = currentImagePath?.toUri()
        }
    }

    // Tanlov dialogi
    private fun showImageSourceDialog() {
        val options = arrayOf("Gallery", "Camera")
        AlertDialog.Builder(this)
            .setTitle("Select Image Source")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> galleryLauncher.launch("image/*")
                    1 -> {
                        val imageFile = createImageFile()
                        photoUri = FileProvider.getUriForFile(
                            this,
                            "${packageName}.fileprovider",
                            imageFile
                        )
                        cameraLauncher.launch(photoUri)
                    }
                }
            }
            .show()
    }

    private fun createImageFile(): File {
        val format = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val externalFileDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_$format", ".jpg", externalFileDir).apply {
            currentImagePath = absolutePath
        }
    }
}