package com.shevie232.posttest4

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextUtils
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.lifecycle.Observer
import com.shevie232.posttest4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: KTPDatabase
    private lateinit var dao: KTPDao
    private lateinit var appExecutors: AppExecutor

    private val statusPernikahanOptions = arrayOf("Belum Menikah", "Menikah", "Cerai")
    private var currentKtpList: List<KTP> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        db = KTPDatabase.getDatabase(applicationContext)
        dao = db.ktpDao()

        setupSpinner()
        observeData()

        binding.btnSimpan.setOnClickListener {
            simpanData()
        }

        binding.btnReset.setOnClickListener {
            resetData()
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusPernikahanOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spStatusPernikahan.adapter = adapter
    }

    private fun observeData() {
        dao.getAllKTP().observe(this, Observer { ktpList ->
            currentKtpList = ktpList
            updateKTPListUI(ktpList)
        })
    }

    private fun updateKTPListUI(ktpList: List<KTP>) {
        if (ktpList.isEmpty()) {
            binding.tvDaftarWarga.text = "Belum ada data warga yang tersimpan."
            binding.lvData.adapter = null
        } else {
            val builder = StringBuilder()
            val listForAdapter = mutableListOf<String>()

            ktpList.forEachIndexed { index, ktp ->

                builder.append("${index + 1}. ${ktp.nama} (${ktp.jenisKelamin}) - ${ktp.statusPernikahan}\n")
                builder.append("   NIK: ${ktp.nik}\n")
                builder.append("   Alamat: RT ${ktp.rt}/RW ${ktp.rw}, ${ktp.desa}, ${ktp.kecamatan}, ${ktp.kabupaten}\n\n")

                // Teks untuk ListView (hanya nama, agar bisa diklik)
                listForAdapter.add(ktp.nama ?: "Data ${index + 1}")
            }
            binding.tvDaftarWarga.text = builder.toString()

            val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listForAdapter)
            binding.lvData.adapter = adapter
            binding.lvData.setOnItemClickListener { _, _, position, _ ->
                val selectedKTP = currentKtpList[position]
                val detailIntent = Intent(this@MainActivity, DetailActivity::class.java)
                detailIntent.putExtra("KEY_ID", selectedKTP.id)
                startActivity(detailIntent)
            }
        }
    }

    private fun simpanData() {
        // Ambil data dari UI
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

        // Validasi
        if (TextUtils.isEmpty(nama) || TextUtils.isEmpty(nik) || TextUtils.isEmpty(kabupaten) ||
            TextUtils.isEmpty(kecamatan) || TextUtils.isEmpty(desa) || TextUtils.isEmpty(rt) ||
            TextUtils.isEmpty(rw) || TextUtils.isEmpty(jenisKelamin)) {

            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        // Buat objek KTP baru
        val newKTP = KTP(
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

        // Simpan ke database di background thread
        appExecutors.diskIO.execute {
            dao.insert(newKTP)
            // Kosongkan form di UI thread
            runOnUiThread {
                clearForm()
                Toast.makeText(this, "Data KTP berhasil disimpan!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun resetData() {
        appExecutors.diskIO.execute {
            dao.deleteAll()
            // Update UI di main thread
            runOnUiThread {
                clearForm()
                Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearForm() {
        binding.etNama.text.clear()
        binding.etNIK.text.clear()
        binding.etKabupaten.text.clear()
        binding.etKecamatan.text.clear()
        binding.etDesa.text.clear()
        binding.etRT.text.clear()
        binding.etRW.text.clear()
        binding.rgJenisKelamin.clearCheck()
        binding.spStatusPernikahan.setSelection(0)
    }
}