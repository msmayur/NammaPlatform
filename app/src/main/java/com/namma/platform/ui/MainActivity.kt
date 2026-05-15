package com.namma.platform.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.namma.platform.R
import com.namma.platform.data.FavouritesManager
import com.namma.platform.data.model.Station
import com.namma.platform.ui.adapter.TrainAdapter
import com.namma.platform.viewmodel.StationViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: StationViewModel
    private lateinit var trainAdapter: TrainAdapter
    private lateinit var favouritesManager: FavouritesManager

    private lateinit var etSearch: EditText
    private lateinit var lvStations: ListView
    private lateinit var llSelectedStation: LinearLayout
    private lateinit var tvSelectedStationKannada: TextView
    private lateinit var tvSelectedStationEnglish: TextView
    private lateinit var tvNextTrainsLabel: TextView
    private lateinit var rvTrains: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var btnFavourite: Button
    private lateinit var llFavouritesSection: LinearLayout
    private lateinit var llFavouritesChips: LinearLayout

    private var allStations = listOf<Station>()
    private var filteredStations = listOf<Station>()
    private var selectedStation: Station? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        favouritesManager = FavouritesManager(this)
        initViews()
        setupRecyclerView()
        setupViewModel()
        setupSearch()
        setupButtons()
        loadLastStation()
    }

    override fun onResume() {
        super.onResume()
        refreshFavouriteChips()
    }

    private fun initViews() {
        etSearch = findViewById(R.id.etSearch)
        lvStations = findViewById(R.id.lvStations)
        llSelectedStation = findViewById(R.id.llSelectedStation)
        tvSelectedStationKannada = findViewById(R.id.tvSelectedStationKannada)
        tvSelectedStationEnglish = findViewById(R.id.tvSelectedStationEnglish)
        tvNextTrainsLabel = findViewById(R.id.tvNextTrainsLabel)
        rvTrains = findViewById(R.id.rvTrains)
        tvEmpty = findViewById(R.id.tvEmpty)
        btnFavourite = findViewById(R.id.btnFavourite)
        llFavouritesSection = findViewById(R.id.llFavouritesSection)
        llFavouritesChips = findViewById(R.id.llFavouritesChips)
    }

    private fun setupRecyclerView() {
        trainAdapter = TrainAdapter(this, emptyList())
        rvTrains.layoutManager = LinearLayoutManager(this)
        rvTrains.adapter = trainAdapter
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[StationViewModel::class.java]

        viewModel.stations.observe(this) { stations ->
            allStations = stations
            filteredStations = stations
            refreshFavouriteChips()
        }

        viewModel.trains.observe(this) { trains ->
            tvEmpty.visibility = if (trains.isEmpty()) View.VISIBLE else View.GONE
            trainAdapter.updateTrains(trains)
            tvNextTrainsLabel.visibility = View.VISIBLE
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                filteredStations = if (query.isEmpty()) allStations
                else allStations.filter {
                    it.stationName.lowercase().contains(query) ||
                    it.stationNameKannada.contains(query) ||
                    it.stationCode.lowercase().contains(query)
                }
                val displayList = filteredStations.map { "${it.stationNameKannada} · ${it.stationName}" }
                lvStations.adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, displayList)
                lvStations.visibility = if (query.isEmpty()) View.GONE else View.VISIBLE
            }
        })

        lvStations.setOnItemClickListener { _, _, position, _ ->
            selectStation(filteredStations[position])
        }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnChat).setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }

        findViewById<Button>(R.id.btnHelp).setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }

        btnFavourite.setOnClickListener {
            selectedStation?.let { station ->
                if (favouritesManager.isFavourite(station.stationCode)) {
                    favouritesManager.removeFavourite(station.stationCode)
                    btnFavourite.text = "☆"
                    Toast.makeText(this, "Removed from favourites", Toast.LENGTH_SHORT).show()
                } else {
                    favouritesManager.addFavourite(station.stationCode)
                    btnFavourite.text = "⭐"
                    Toast.makeText(this, "Added to favourites!", Toast.LENGTH_SHORT).show()
                }
                refreshFavouriteChips()
            }
        }
    }

    private fun selectStation(station: Station) {
        selectedStation = station
        viewModel.selectStation(station)
        favouritesManager.saveLastStation(station.stationCode)

        etSearch.setText("")
        lvStations.visibility = View.GONE
        llSelectedStation.visibility = View.VISIBLE
        tvSelectedStationKannada.text = station.stationNameKannada
        tvSelectedStationEnglish.text = station.stationName
        tvEmpty.visibility = View.GONE

        btnFavourite.text = if (favouritesManager.isFavourite(station.stationCode)) "⭐" else "☆"
    }

    private fun loadLastStation() {
        val lastCode = favouritesManager.getLastStation()
        if (lastCode != null) {
            viewModel.stations.observe(this) { stations ->
                val station = stations.find { it.stationCode == lastCode }
                if (station != null && selectedStation == null) {
                    selectStation(station)
                }
            }
        }
    }

    private fun refreshFavouriteChips() {
        llFavouritesChips.removeAllViews()
        val favCodes = favouritesManager.getFavourites()
        if (favCodes.isEmpty()) {
            llFavouritesSection.visibility = View.GONE
            return
        }

        llFavouritesSection.visibility = View.VISIBLE
        val dp = resources.displayMetrics.density

        favCodes.forEach { code ->
            val station = allStations.find { it.stationCode == code } ?: return@forEach
            val btn = Button(this).apply {
                text = station.stationNameKannada
                setTextColor(Color.BLACK)
                textSize = 12f
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (36 * dp).toInt()
                )
                params.setMargins(0, 0, (8 * dp).toInt(), 0)
                layoutParams = params
                setBackgroundColor(resources.getColor(R.color.primary_yellow, null))
                setOnClickListener { selectStation(station) }
            }
            llFavouritesChips.addView(btn)
        }
    }
}
