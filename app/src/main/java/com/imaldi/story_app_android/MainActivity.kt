package com.imaldi.story_app_android

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.imaldi.story_app_android.databinding.ActivityMainBinding
import com.imaldi.story_app_android.ui.ViewModelFactory
import com.imaldi.story_app_android.ui.add.AddStoryActivity
import com.imaldi.story_app_android.ui.auth.LoginActivity
import com.imaldi.story_app_android.ui.detail.DetailActivity
import com.imaldi.story_app_android.ui.main.LoadingStateAdapter
import com.imaldi.story_app_android.ui.main.MainViewModel
import com.imaldi.story_app_android.ui.main.StoryAdapter
import com.imaldi.story_app_android.ui.maps.MapsActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel by viewModels<MainViewModel> {
        ViewModelFactory.getInstance(this)
    }
    private lateinit var storyAdapter: StoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        setupRecyclerView()
        observeSession()

        binding.fabAddStory.setOnClickListener {
            startActivity(Intent(this, AddStoryActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        storyAdapter = StoryAdapter { story ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_NAME, story.name)
                putExtra(DetailActivity.EXTRA_DESCRIPTION, story.description)
                putExtra(DetailActivity.EXTRA_PHOTO_URL, story.photoUrl)
            }
            startActivity(intent)
        }
        storyAdapter.addLoadStateListener { loadStates ->
            val refreshState = loadStates.refresh
            binding.progressBar.visibility =
                if (refreshState is LoadState.Loading) View.VISIBLE else View.GONE
            if (refreshState is LoadState.Error) {
                Toast.makeText(
                    this,
                    refreshState.error.localizedMessage ?: "Failed to load stories",
                    Toast.LENGTH_SHORT
                ).show()
            }
            val isEmpty = refreshState is LoadState.NotLoading &&
                loadStates.append.endOfPaginationReached &&
                storyAdapter.itemCount < 1
            binding.tvEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
        }
        binding.rvStories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = storyAdapter.withLoadStateFooter(
                footer = LoadingStateAdapter { storyAdapter.retry() }
            )
        }
    }

    private fun observeSession() {
        viewModel.getSession().observe(this) { user ->
            if (!user.isLogin || user.token.isEmpty()) {
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            } else {
                loadStories(user.token)
            }
        }
    }

    private fun loadStories(token: String) {
        viewModel.getStories(token).observe(this) { pagingData ->
            storyAdapter.submitData(lifecycle, pagingData)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_maps -> {
                startActivity(Intent(this, MapsActivity::class.java))
                true
            }

            R.id.action_logout -> {
                viewModel.logout()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
