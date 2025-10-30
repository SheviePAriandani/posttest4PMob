package com.shevie232.posttest4

import android.R
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.shevie232.posttest4.databinding.ActivityDetailBinding
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var appExecutors: AppExecutor
    private lateinit var dao: KTPDao
    private var ktpId: Int = -1
    private lateinit var selectedKTP: KTP

    private val statusPernikahanOptions = arrayOf("Belum Menikah", "Menikah", "Cerai")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        dao = KTPDatabase.getDatabase(this).ktpDao()

        setupSpinner()

        ktpId = intent.getIntExtra("KEY_ID", -1)

        if (ktpId == -1) {
            Toast.makeText(this, "Gagal memuat data KTP", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadKTPData()

        binding.btnUpdate.setOnClickListener {
            updateData()
        }

        binding.btnDelete.setOnClickListener {
            deleteData()
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, R.layout.simple_spinner_item, statusPernikahanOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spStatusPernikahan.adapter = adapter
    }

    private fun loadKTPData() {
        appExecutors.diskIO.execute {
            selectedKTP = dao.getKTPById(ktpId)

            appExecutors.mainThread.execute {
                binding.etNama.setText(selectedKTP.nama)
                binding.etNIK.setText(selectedKTP.nik)
                binding.etKabupaten.setText(selectedKTP.kabupaten)
                binding.etKecamatan.setText(selectedKTP.kecamatan)
                binding.etDesa.setText(selectedKTP.desa)
                binding.etRT.setText(selectedKTP.rt)
                binding.etRW.setText(selectedKTP.rw)

                if (selectedKTP.jenisKelamin == "Laki-Laki") {
                    binding.rbLaki.isChecked = true
                } else if (selectedKTP.jenisKelamin == "Perempuan") {
                    binding.rbPerempuan.isChecked = true
                }

                val statusPosition = statusPernikahanOptions.indexOf(selectedKTP.statusPernikahan)
                if (statusPosition >= 0) {
                    binding.spStatusPernikahan.setSelection(statusPosition)
                }
            }
        }
    }

    private fun updateData() {

        val nama = binding.etNama.text.toString().trim()
        val nik = binding.etNIK.text.toString().trim()
        val kabupaten = binding.etKabupaten.text.toString().trim()
        val kecamatan = binding.etKecamatan.text.toString().trim()
        val desa = binding.etDesa.text.toString().trim()
        val rt = binding.etRT.text.toString().trim()
        val rw = binding.etRW.text.toString().trim()

        val selectedJenisKelaminId = binding.rgJenisKelamin.checkedRadioButtonId
        val jenisKelamin = if (selectedJenisKelaminId != -1) {
            findViewById<RadioButton>(selectedJenisKelaminId).text.toString()
        } else {
            ""
        }

        val statusPernikahan = binding.spStatusPernikahan.selectedItem.toString()

        val updatedKTP = selectedKTP.copy(
            nama = nama,
            nik = nik,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            rt = rt,
            rw = rw,
            jenisKelamin = jenisKelamin,
            statusPernikahan = statusPernikahan
        )

        appExecutors.diskIO.execute {
            dao.update(updatedKTP)

            runOnUiThread {
                Toast.makeText(this, "Data KTP berhasil diperbarui", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun deleteData() {
        appExecutors.diskIO.execute {
            dao.delete(selectedKTP)

            runOnUiThread {
                Toast.makeText(this, "Data KTP berhasil dihapus", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}

