package com.example.myapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.myapplication.data.MovieDetail
import com.example.myapplication.data.MovieItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// TMDB Genre Map: Name to ID
val tmdbGenres = listOf(
    "All" to null,
    "Action" to 28,
    "Adventure" to 12,
    "Animation" to 16,
    "Comedy" to 35,
    "Crime" to 80,
    "Documentary" to 99,
    "Drama" to 18,
    "Family" to 10751,
    "Fantasy" to 14,
    "History" to 36,
    "Horror" to 27,
    "Music" to 10402,
    "Mystery" to 9648,
    "Romance" to 10749,
    "Sci-Fi" to 878,
    "Thriller" to 53,
    "War" to 10752,
    "Western" to 37
)

enum class NavigationTab {
    HOME, SEARCH, PROFILE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(viewModel: MovieViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(NavigationTab.HOME) }
    val detailState by viewModel.detailState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.fillMaxSize(),
                drawerContainerColor = Color(0xFF121212)
            ) {
                CineSearchNavMenu(
                    viewModel = viewModel,
                    onClose = { scope.launch { drawerState.close() } },
                    onCategorySelect = { categoryKey ->
                        scope.launch { drawerState.close() }
                        viewModel.clearSelectedMovie()
                        viewModel.fetchCategory(categoryKey)
                        selectedTab = NavigationTab.HOME
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Menu Drawer",
                                tint = Color.White
                            )
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CineSearch",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color(0xFF1F1F1F)
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF1F1F1F),
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == NavigationTab.HOME && detailState is DetailUiState.Idle,
                        onClick = {
                            viewModel.clearSelectedMovie()
                            selectedTab = NavigationTab.HOME
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", color = Color.White) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == NavigationTab.SEARCH && detailState is DetailUiState.Idle,
                        onClick = {
                            viewModel.clearSelectedMovie()
                            selectedTab = NavigationTab.SEARCH
                        },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        label = { Text("Search", color = Color.White) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == NavigationTab.PROFILE && detailState is DetailUiState.Idle,
                        onClick = {
                            viewModel.clearSelectedMovie()
                            selectedTab = NavigationTab.PROFILE
                        },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile", color = Color.White) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFF121212))
            ) {
                when (val state = detailState) {
                    is DetailUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFFF5C518))
                        }
                    }
                    is DetailUiState.Success -> {
                        MovieDetailsScreen(
                            detail = state.detail,
                            onBackClick = { viewModel.clearSelectedMovie() }
                        )
                    }
                    is DetailUiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.clearSelectedMovie() }) {
                                Text("Go Back")
                            }
                        }
                    }
                    is DetailUiState.Idle -> {
                        when (selectedTab) {
                            NavigationTab.HOME -> HomeDashboardScreen(
                                viewModel = viewModel,
                                onMovieClick = { id -> viewModel.fetchMovieDetails(id) },
                                onNavigateToSearch = { selectedTab = NavigationTab.SEARCH }
                            )
                            NavigationTab.SEARCH -> SearchScreen(
                                viewModel = viewModel,
                                onMovieClick = { id -> viewModel.fetchMovieDetails(id) }
                            )
                            NavigationTab.PROFILE -> ProfileScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

// --- NEW FILTER & SORT HEADER COMPONENT ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterAndSortHeader(
    selectedGenreId: Int?,
    onGenreSelected: (Int?) -> Unit,
    onSortSelected: (String) -> Unit
) {
    var showSortBottomSheet by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Filter Movies",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            IconButton(onClick = { showSortBottomSheet = true }) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Sort and Filter",
                    tint = Color(0xFFF5C518)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        // Horizontal Genre Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tmdbGenres.forEach { (genreName, genreId) ->
                val isSelected = selectedGenreId == genreId
                FilterChip(
                    selected = isSelected,
                    onClick = { onGenreSelected(genreId) },
                    label = { Text(genreName, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFF5C518),
                        selectedLabelColor = Color.Black,
                        containerColor = Color(0xFF2C2C2C),
                        labelColor = Color.White
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }
    }

    // Sort Bottom Sheet Modal
    if (showSortBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortBottomSheet = false },
            containerColor = Color(0xFF1F1F1F)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Sort By",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF5C518)
                )
                listOf(
                    "Popularity Descending" to "popularity.desc",
                    "Popularity Ascending" to "popularity.asc",
                    "Rating High to Low" to "vote_average.desc",
                    "Release Date (Newest)" to "primary_release_date.desc"
                ).forEach { (label, sortCode) ->
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSortSelected(sortCode)
                                showSortBottomSheet = false
                            }
                            .padding(vertical = 12.dp)
                    )
                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                }
            }
        }
    }
}

@Composable
fun HomeDashboardScreen(
    viewModel: MovieViewModel,
    onMovieClick: (String) -> Unit,
    onNavigateToSearch: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val homeUiState by viewModel.homeUiState.collectAsState()
    val selectedGenreId by viewModel.selectedGenreId.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        if (homeUiState is MovieUiState.Idle) {
            viewModel.fetchHomeMovies("Avengers")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search title...", color = Color.Gray) },
                trailingIcon = {
                    IconButton(onClick = {
                        if (searchQuery.isNotBlank()) {
                            viewModel.clearSelectedMovie()
                            viewModel.searchMovies(searchQuery)
                            keyboardController?.hide()
                            onNavigateToSearch()
                        }
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(onSearch = {
                    if (searchQuery.isNotBlank()) {
                        viewModel.clearSelectedMovie()
                        viewModel.searchMovies(searchQuery)
                    }
                    keyboardController?.hide()
                    onNavigateToSearch()
                }),
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFFF5C518),
                    unfocusedBorderColor = Color.Gray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }

        // ADDED FILTER AND SORT HEADER
        item {
            FilterAndSortHeader(
                selectedGenreId = selectedGenreId,
                onGenreSelected = { genreId ->
                    viewModel.selectGenreFilter(genreId)
                },
                onSortSelected = { sortCode ->
                    viewModel.selectGenreFilter(selectedGenreId, sortCode)
                }
            )
        }

        when (val state = homeUiState) {
            is MovieUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFFF5C518))
                    }
                }
            }
            is MovieUiState.Success -> {
                val movies = state.movies
                if (movies.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No content available for this filter.", color = Color.Gray)
                        }
                    }
                } else {
                    item { CategorySection("MOVIES", movies, onMovieClick) }
                    item { CategorySection("RECOMMENDED", movies.shuffled(), onMovieClick) }
                    item { CategorySection("RECENT RELEASES", movies.reversed(), onMovieClick) }
                }
            }
            is MovieUiState.Error -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.fetchHomeMovies("Avengers") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5C518))
                        ) {
                            Text("Retry", color = Color.Black)
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
fun MovieDetailsScreen(
    detail: MovieDetail,
    onBackClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        }
        item {
            Text(
                text = detail.title ?: "Untitled Movie",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(190.dp)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    AsyncImage(
                        model = detail.posterUrl ?: detail.poster ?: "",
                        contentDescription = detail.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Description",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFFF5C518)
                )
                Text(
                    text = detail.plot ?: detail.description ?: "No description provided.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray,
                    lineHeight = 20.sp
                )
            }
        }
        item {
            Text(
                text = "Movie Details",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFFF5C518),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        item {
            val directorList = detail.directors
            val directorNames = when {
                !directorList.isNullOrEmpty() -> directorList.mapNotNull { it.name }.joinToString(", ")
                !detail.director.isNullOrBlank() -> detail.director!!
                else -> "N/A"
            }
            DetailBlockRow(
                label = "Director",
                value = if (directorNames.isNotBlank()) directorNames else "N/A"
            )
        }
        item {
            val castList = detail.cast
            val actorsString = detail.actors
            val castDisplay = when {
                !castList.isNullOrEmpty() -> castList.mapNotNull { it.displayName }.take(6).joinToString(", ")
                !actorsString.isNullOrBlank() -> actorsString.split(", ").take(6).joinToString(", ")
                else -> "N/A"
            }
            DetailBlockRow(
                label = "Cast",
                value = castDisplay
            )
        }
        item {
            DetailBlockRow(
                label = "Genre",
                value = detail.genres?.joinToString(", ") ?: detail.genre ?: "N/A"
            )
        }
        item {
            DetailBlockRow(
                label = "Duration",
                value = detail.runtime ?: detail.duration ?: "N/A"
            )
        }
        item {
            DetailBlockRow(
                label = "Release Year",
                value = detail.releaseYear?.toString() ?: detail.year?.toString() ?: "N/A"
            )
        }
        item {
            val ratingValue = detail.rating ?: detail.imdbRating ?: 0.0
            DetailBlockRowWithContent(label = "Rating") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StarRatingBar(rating = ratingValue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$ratingValue / 10",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CineSearchNavMenu(
    viewModel: MovieViewModel,
    onClose: () -> Unit,
    onCategorySelect: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFFF5C518),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "CineSearch",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .background(Color(0xFFF5C518), CircleShape)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close navigation drawer",
                        tint = Color.Black
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    MenuSection(
                        title = "Movies",
                        icon = Icons.Default.Movie,
                        items = listOf(
                            "Popular" to "movie_popular",
                            "Now Playing" to "movie_now_playing",
                            "Upcoming" to "movie_upcoming",
                            "Top Rated" to "movie_top_rated"
                        ),
                        onCategorySelect = onCategorySelect
                    )
                }
                item {
                    MenuSection(
                        title = "TV Shows",
                        icon = Icons.Default.Tv,
                        items = listOf(
                            "Popular TV" to "tv_popular",
                            "Airing Today" to "tv_airing_today",
                            "On TV" to "tv_on_the_air",
                            "Top Rated TV" to "tv_top_rated"
                        ),
                        onCategorySelect = onCategorySelect
                    )
                }
            }
        }
    }
}

@Composable
fun MenuSection(
    title: String,
    icon: ImageVector,
    items: List<Pair<String, String>>,
    onCategorySelect: (String) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFF5C518),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
        items.forEach { (displayLabel, categoryKey) ->
            Text(
                text = displayLabel,
                color = Color.LightGray,
                fontSize = 14.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCategorySelect(categoryKey) }
                    .padding(vertical = 6.dp)
            )
        }
    }
}

@Composable
fun CategorySection(
    title: String,
    movies: List<MovieItem>,
    onMovieClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(movies) { movie ->
                WireframeMovieCard(movie = movie, onClick = { onMovieClick(movie.id) })
            }
        }
    }
}

@Composable
fun WireframeMovieCard(movie: MovieItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(130.dp)
            .height(180.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(4.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = movie.posterUrl ?: movie.poster ?: "",
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(4.dp)
            ) {
                Text(
                    text = movie.title ?: "Title",
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SearchScreen(
    viewModel: MovieViewModel,
    onMovieClick: (String) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val uiState by viewModel.searchUiState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.length >= 2) {
            delay(500)
            viewModel.searchMovies(trimmed)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { newQuery -> viewModel.updateSearchQuery(newQuery) },
            placeholder = { Text("Search movie title...", color = Color.Gray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear text", tint = Color.Gray)
                    }
                } else {
                    IconButton(onClick = {
                        if (searchQuery.isNotBlank()) {
                            viewModel.clearSelectedMovie()
                            viewModel.searchMovies(searchQuery)
                            keyboardController?.hide()
                        }
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(onSearch = {
                if (searchQuery.isNotBlank()) {
                    viewModel.clearSelectedMovie()
                    viewModel.searchMovies(searchQuery)
                    keyboardController?.hide()
                }
            }),
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFF5C518),
                unfocusedBorderColor = Color.Gray
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = uiState) {
            is MovieUiState.Idle -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Type a title above or press search!", color = Color.Gray)
                }
            }
            is MovieUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFFF5C518))
                }
            }
            is MovieUiState.Success -> {
                if (state.movies.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No movies found for \"$searchQuery\"", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.movies) { movie ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onMovieClick(movie.id) },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1F1F)),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = movie.posterUrl ?: movie.poster,
                                        contentDescription = movie.title,
                                        modifier = Modifier
                                            .size(60.dp, 80.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = movie.title ?: "Unknown Title",
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Rating: ${movie.rating ?: movie.imdbRating ?: "N/A"}",
                                            color = Color.LightGray,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        movie.releaseYear?.let { year ->
                                            Text(
                                                text = "Year: $year",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            is MovieUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// UPDATED STEP 2 CODE: Dynamic Profile Section
// ==========================================

@Composable
fun ProfileScreen(viewModel: MovieViewModel = viewModel()) {
    // Collect profile states from MovieViewModel
    val username by viewModel.username.collectAsState()
    val firstName by viewModel.firstName.collectAsState()
    val lastName by viewModel.lastName.collectAsState()
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()

    // State for controlling the Edit Profile Dialog
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Avatar
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "User Avatar",
                modifier = Modifier.size(64.dp),
                tint = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Dynamic Editable Username Header
        Text(
            text = username.uppercase(),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Profile Details Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Details:",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 16.sp
            )

            // Edit Profile Dialog Trigger
            IconButton(onClick = { showEditDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profile",
                    tint = Color(0xFFF5C518)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Profile Details List
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileDetailRow(label = "First Name", value = firstName)
            ProfileDetailRow(label = "Last Name", value = lastName)
            ProfileDetailRow(label = "Email", value = email)
            ProfileDetailRow(label = "Password", value = password)
        }
    }

    // Modal Sheet for Editing Profile
    if (showEditDialog) {
        EditProfileDialog(
            currentUsername = username,
            currentFirstName = firstName,
            currentLastName = lastName,
            currentEmail = email,
            onDismiss = { showEditDialog = false },
            onSave = { newUsername, newFirst, newLast, newEmail, newPass ->
                viewModel.updateProfile(newUsername, newFirst, newLast, newEmail, newPass)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun ProfileDetailRow(label: String, value: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2C2C2C), shape = RoundedCornerShape(4.dp))
            .padding(vertical = 10.dp, horizontal = 16.dp)
    ) {
        Column {
            Text(text = label, color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun EditProfileDialog(
    currentUsername: String,
    currentFirstName: String,
    currentLastName: String,
    currentEmail: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var newUsername by remember { mutableStateOf(currentUsername) }
    var newFirstName by remember { mutableStateOf(currentFirstName) }
    var newLastName by remember { mutableStateOf(currentLastName) }
    var newEmail by remember { mutableStateOf(currentEmail) }
    var newPassword by remember { mutableStateOf("") }

    // Reusable options to turn off predictive text & suggestions
    val noSuggestionsOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        autoCorrectEnabled = false
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1F1F1F),
        title = {
            Text(
                text = "Edit Profile",
                color = Color(0xFFF5C518),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = newUsername,
                    onValueChange = { newUsername = it },
                    label = { Text("Username / Nickname", color = Color.Gray) },
                    singleLine = true,
                    keyboardOptions = noSuggestionsOptions,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFF5C518),
                        unfocusedBorderColor = Color.Gray
                    )
                )
                OutlinedTextField(
                    value = newFirstName,
                    onValueChange = { newFirstName = it },
                    label = { Text("First Name", color = Color.Gray) },
                    singleLine = true,
                    keyboardOptions = noSuggestionsOptions,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFF5C518),
                        unfocusedBorderColor = Color.Gray
                    )
                )
                OutlinedTextField(
                    value = newLastName,
                    onValueChange = { newLastName = it },
                    label = { Text("Last Name", color = Color.Gray) },
                    singleLine = true,
                    keyboardOptions = noSuggestionsOptions,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFF5C518),
                        unfocusedBorderColor = Color.Gray
                    )
                )
                OutlinedTextField(
                    value = newEmail,
                    onValueChange = { newEmail = it },
                    label = { Text("Email", color = Color.Gray) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        autoCorrectEnabled = false
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFF5C518),
                        unfocusedBorderColor = Color.Gray
                    )
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password (optional)", color = Color.Gray) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFF5C518),
                        unfocusedBorderColor = Color.Gray
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(newUsername, newFirstName, newLastName, newEmail, newPassword) }
            ) {
                Text("Save", color = Color(0xFFF5C518), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}

@Composable
fun DetailBlockRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2C2C2C), shape = RoundedCornerShape(4.dp))
            .padding(vertical = 8.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color.White,
            modifier = Modifier.weight(0.3f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            color = Color.LightGray,
            modifier = Modifier.weight(0.7f)
        )
    }
}

@Composable
fun DetailBlockRowWithContent(label: String, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2C2C2C), shape = RoundedCornerShape(4.dp))
            .padding(vertical = 8.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
        content()
    }
}

@Composable
fun StarRatingBar(rating: Double) {
    val stars = (rating / 2.0).coerceIn(0.0, 5.0).toInt()
    Row {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < stars) Icons.Default.Star else Icons.Outlined.Star,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color(0xFFF5C518)
            )
        }
    }
}