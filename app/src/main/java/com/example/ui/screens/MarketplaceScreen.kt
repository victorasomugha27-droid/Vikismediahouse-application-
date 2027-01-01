package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BrandCatalog
import com.example.data.EnquiryCategory
import com.example.data.JobOfferItem
import com.example.data.LiveNewsRepository
import com.example.data.MarketplaceProduct
import com.example.data.MediaBookmark
import com.example.data.MediaType
import com.example.data.PartnerMarketplaceRepository
import com.example.data.PartnerMarketplaceState
import com.example.data.PartnerStore
import com.example.data.ServiceEnquiry
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SmartEditorialImage
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.IvoryBright
import com.example.ui.theme.WarmGold

private const val PRODUCT_PAGE_SIZE = 24

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    initialTab: Int = 0,
    partnerState: PartnerMarketplaceState,
    bookmarks: List<MediaBookmark>,
    enquiries: List<ServiceEnquiry>,
    isActionLoading: Boolean,
    onRefreshPartnerGoods: () -> Unit,
    onToggleProductBookmark: (MarketplaceProduct, Boolean) -> Unit,
    onToggleJobBookmark: (JobOfferItem, Boolean) -> Unit,
    onSubmitEnquiry: (EnquiryCategory, String, String, String?, () -> Unit) -> Unit,
    cartCount: Int = 0,
    onAddToCart: (MarketplaceProduct, Int?) -> Unit = { _, _ -> },
    onOpenCart: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }

    Column(modifier = modifier.fillMaxSize()) {
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTab),
                    color = WarmGold,
                    height = 3.dp
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Market", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("marketplace_tab_goods")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Services", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("marketplace_tab_services")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Jobs", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Filled.Work, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("marketplace_tab_jobs")
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("Radio Ads", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("marketplace_tab_radio_ads")
            )
        }

        when (selectedTab) {
            0 -> PartnerGoodsCatalogTab(
                partnerState = partnerState,
                bookmarks = bookmarks,
                onRefresh = onRefreshPartnerGoods,
                onToggleProductBookmark = onToggleProductBookmark,
                onSwitchToServices = { selectedTab = 1 },
                cartCount = cartCount,
                onAddToCart = onAddToCart,
                onOpenCart = onOpenCart
            )
            1 -> MediaServicesTab(
                enquiries = enquiries,
                isActionLoading = isActionLoading,
                onSubmitEnquiry = onSubmitEnquiry
            )
            2 -> JobOffersTab(
                bookmarks = bookmarks,
                enquiries = enquiries,
                isActionLoading = isActionLoading,
                onToggleJobBookmark = onToggleJobBookmark,
                onSubmitEnquiry = onSubmitEnquiry
            )
            else -> RadioAdvertsTab(
                enquiries = enquiries,
                isActionLoading = isActionLoading,
                onSubmitEnquiry = onSubmitEnquiry
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PartnerGoodsCatalogTab(
    partnerState: PartnerMarketplaceState,
    bookmarks: List<MediaBookmark>,
    onRefresh: () -> Unit,
    onToggleProductBookmark: (MarketplaceProduct, Boolean) -> Unit,
    onSwitchToServices: () -> Unit,
    cartCount: Int = 0,
    onAddToCart: (MarketplaceProduct, Int?) -> Unit = { _, _ -> },
    onOpenCart: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedStore by remember { mutableStateOf<PartnerStore?>(null) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var visibleCount by remember { mutableIntStateOf(PRODUCT_PAGE_SIZE) }
    var inspectedProduct by remember { mutableStateOf<MarketplaceProduct?>(null) }

    val allProducts = when (partnerState) {
        is PartnerMarketplaceState.Loaded -> partnerState.products
        is PartnerMarketplaceState.Error -> partnerState.cachedProducts
        PartnerMarketplaceState.Loading -> emptyList()
    }
    val lastUpdatedMs = when (partnerState) {
        is PartnerMarketplaceState.Loaded -> partnerState.lastUpdatedMs
        is PartnerMarketplaceState.Error -> partnerState.lastUpdatedMs
        PartnerMarketplaceState.Loading -> 0L
    }
    val isRefreshing = (partnerState as? PartnerMarketplaceState.Loaded)?.isRefreshing == true
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.mediaId }.toSet() }

    val ugoCount = remember(allProducts) { allProducts.count { it.store == PartnerStore.UGOJULI } }
    val janeyCount = remember(allProducts) { allProducts.count { it.store == PartnerStore.JANEY_ROYAL } }

    val storeFiltered = remember(allProducts, selectedStore) {
        if (selectedStore == null) allProducts else allProducts.filter { it.store == selectedStore }
    }
    val phoneCount = remember(storeFiltered) { storeFiltered.count { it.category.contains("phone", true) } }
    val laptopCount = remember(storeFiltered) { storeFiltered.count { it.category.contains("laptop", true) } }
    val shoeCount = remember(storeFiltered) { storeFiltered.count { it.category.contains("shoe", true) } }

    val categories = remember(storeFiltered) {
        val quick = buildList {
            add("All")
            if (phoneCount > 0) add("Phones ($phoneCount)")
            if (laptopCount > 0) add("Laptops ($laptopCount)")
            if (shoeCount > 0) add("Shoes ($shoeCount)")
        }
        val extra = storeFiltered.map { it.category }
            .filterNot { it.contains("phone", true) || it.contains("laptop", true) || it.contains("shoe", true) }
            .distinct()
            .sorted()
        quick + extra
    }
    val activeCategory = if (categories.contains(selectedCategory)) selectedCategory else "All"

    val filteredProducts = remember(storeFiltered, activeCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        storeFiltered.filter { p ->
            val catOk = when {
                activeCategory == "All" -> true
                activeCategory.startsWith("Phones") -> p.category.contains("phone", true)
                activeCategory.startsWith("Laptops") -> p.category.contains("laptop", true)
                activeCategory.startsWith("Shoes") -> p.category.contains("shoe", true)
                else -> p.category.equals(activeCategory, ignoreCase = true)
            }
            catOk &&
                (q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.category.lowercase().contains(q) ||
                    p.store.displayName.lowercase().contains(q))
        }
    }
    val shownProducts = remember(filteredProducts, visibleCount) {
        filteredProducts.take(visibleCount)
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EditorialSectionHeader(
                        eyebrow = "Partner Stores • +20% Platform Rate",
                        title = "Marketplace Goods",
                        subtitle = if (lastUpdatedMs > 0L) {
                            "$phoneCount Phones • $laptopCount Laptops • $shoeCount Shoes (${allProducts.size} total) • Updated ${LiveNewsRepository.formatTimestampShort(lastUpdatedMs)}"
                        } else {
                            "Phones, laptops, shoes, gadgets, bags, watches & fashion."
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onOpenCart,
                            modifier = Modifier.testTag("marketplace_open_cart_button")
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = "Open cart", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (cartCount > 0) "Bag ($cartCount)" else "Bag")
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("refresh_marketplace_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh marketplace goods",
                                tint = ForestGreen
                            )
                        }
                    }
                }
            }

            // Partner Store Banner Cards
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        PartnerStoreCard(
                            store = PartnerStore.UGOJULI,
                            itemCount = ugoCount,
                            selected = selectedStore == PartnerStore.UGOJULI,
                            onSelect = {
                                selectedStore = if (selectedStore == PartnerStore.UGOJULI) null else PartnerStore.UGOJULI
                                selectedCategory = "All"
                                visibleCount = PRODUCT_PAGE_SIZE
                            },
                            onOpenWebsite = { openExternalUrl(context, PartnerStore.UGOJULI.baseUrl) }
                        )
                    }
                    item {
                        PartnerStoreCard(
                            store = PartnerStore.JANEY_ROYAL,
                            itemCount = janeyCount,
                            selected = selectedStore == PartnerStore.JANEY_ROYAL,
                            onSelect = {
                                selectedStore = if (selectedStore == PartnerStore.JANEY_ROYAL) null else PartnerStore.JANEY_ROYAL
                                selectedCategory = "All"
                                visibleCount = PRODUCT_PAGE_SIZE
                            },
                            onOpenWebsite = { openExternalUrl(context, PartnerStore.JANEY_ROYAL.baseUrl) }
                        )
                    }
                }
            }

            // Search input
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        visibleCount = PRODUCT_PAGE_SIZE
                    },
                    placeholder = { Text("Search shoes, iPhone, laptop, bags, watches...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("marketplace_search_input")
                )
            }

            // Store filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedStore == null,
                            onClick = {
                                selectedStore = null
                                selectedCategory = "All"
                                visibleCount = PRODUCT_PAGE_SIZE
                            },
                            label = { Text("All Stores") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = WarmGold
                            )
                        )
                    }
                    items(PartnerStore.entries) { store ->
                        FilterChip(
                            selected = selectedStore == store,
                            onClick = {
                                selectedStore = store
                                selectedCategory = "All"
                                visibleCount = PRODUCT_PAGE_SIZE
                            },
                            label = { Text(store.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = WarmGold
                            ),
                            modifier = Modifier.testTag("store_chip_${store.name.lowercase()}")
                        )
                    }
                }
            }

            // Category chips
            if (categories.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = activeCategory == cat,
                                onClick = {
                                    selectedCategory = cat
                                    visibleCount = PRODUCT_PAGE_SIZE
                                },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = ForestGreenDeep
                                )
                            )
                        }
                    }
                }
            }

            if (partnerState is PartnerMarketplaceState.Error && allProducts.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Stores temporarily unreachable",
                        message = partnerState.message,
                        icon = Icons.Filled.ShoppingBag
                    )
                }
            } else if (partnerState is PartnerMarketplaceState.Loading && allProducts.isEmpty()) {
                item { LoadingStateCard("Loading goods from UgoJuli Shoe Hub & Janey Royal Collections...") }
            } else if (filteredProducts.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No matching goods",
                        message = "Try clearing your search or choosing another category.",
                        icon = Icons.Filled.Search
                    )
                }
            } else {
                item {
                    Text(
                        text = "Showing ${shownProducts.size} of ${filteredProducts.size} listings • Confirm final price & availability directly on WhatsApp.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // 2-Column Clean Product Grid (Pure photos, zero overlay labels)
                items(shownProducts.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            ProductGridCard(
                                product = product,
                                isSaved = bookmarkedIds.contains(product.id),
                                onClick = { inspectedProduct = product },
                                onToggleSave = { onToggleProductBookmark(product, bookmarkedIds.contains(product.id)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                if (shownProducts.size < filteredProducts.size) {
                    item {
                        OutlinedButton(
                            onClick = { visibleCount += PRODUCT_PAGE_SIZE },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("marketplace_load_more")
                        ) {
                            Text("Load More (${filteredProducts.size - shownProducts.size} remaining)")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Need adverts, filming, or a store listing?",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Browse all ${BrandCatalog.marketplaceOfferings.size} Viki’s Media House services.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Button(
                            onClick = onSwitchToServices,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            Text("Services")
                        }
                    }
                }
            }
        }
    }

    inspectedProduct?.let { product ->
        val isSaved = bookmarkedIds.contains(product.id)
        var chosenSize by remember(product.id) { mutableStateOf(product.sizes.firstOrNull()) }

        ModalBottomSheet(
            onDismissRequest = { inspectedProduct = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmartEditorialImage(
                    imageUrl = product.imageUrl,
                    fallbackResId = R.drawable.img_market_textile,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Text(
                    text = "${product.store.displayName} • ${product.category}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = PartnerMarketplaceRepository.formatNaira(product.priceNgn),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )
                if (product.sizes.isNotEmpty()) {
                    Text(
                        text = "Select EU Size",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(product.sizes) { sz ->
                            FilterChip(
                                selected = chosenSize == sz,
                                onClick = { chosenSize = sz },
                                label = { Text("$sz") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen,
                                    selectedLabelColor = WarmGold
                                )
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Confirm stock, delivery fee, and final payment directly with ${product.store.displayName} before paying.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        onAddToCart(product, chosenSize)
                        inspectedProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("product_add_to_cart_button")
                ) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add to Bag")
                }
                OutlinedButton(
                    onClick = {
                        val waUrl = PartnerMarketplaceRepository.buildStoreWhatsAppUrl(product, chosenSize)
                        openExternalUrl(context, waUrl)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Order / Enquire on WhatsApp")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onToggleProductBookmark(product, isSaved) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isSaved) "Saved" else "Save")
                    }
                    OutlinedButton(
                        onClick = { openExternalUrl(context, product.storeUrl) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Visit Store")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PartnerStoreCard(
    store: PartnerStore,
    itemCount: Int,
    selected: Boolean,
    onSelect: () -> Unit,
    onOpenWebsite: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(262.dp)
            .clickable(onClick = onSelect)
            .testTag("partner_store_${store.name.lowercase()}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) ForestGreenDeep else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) WarmGold else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = store.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) IvoryBright else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onOpenWebsite,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open ${store.displayName}",
                        tint = if (selected) WarmGold else ForestGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = store.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) IvoryBright.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (itemCount > 0) "$itemCount goods loaded" else "Tap refresh to sync",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) WarmGold else MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProductGridCard(
    product: MarketplaceProduct,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("product_card_${product.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            // Pure product photograph with zero overlay labels
            SmartEditorialImage(
                imageUrl = product.imageUrl,
                fallbackResId = R.drawable.img_market_textile,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            Column(
                modifier = Modifier.padding(start = 10.dp, top = 8.dp, bottom = 10.dp, end = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove saved product" else "Save product",
                            tint = if (isSaved) WarmGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = PartnerMarketplaceRepository.formatNaira(product.priceNgn),
                    style = MaterialTheme.typography.titleSmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = product.store.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MediaServicesTab(
    enquiries: List<ServiceEnquiry>,
    isActionLoading: Boolean,
    onSubmitEnquiry: (EnquiryCategory, String, String, String?, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(EnquiryCategory.ADVERTISING) }
    var subject by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }

    val serviceCategories = remember {
        listOf(
            EnquiryCategory.ADVERTISING,
            EnquiryCategory.EVENT_COVERAGE,
            EnquiryCategory.JINGLES_AUDIO,
            EnquiryCategory.DIGITAL_PR,
            EnquiryCategory.MARKETPLACE_LISTING
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "Commercial & Community",
                title = "Service Place",
                subtitle = "${BrandCatalog.marketplaceOfferings.size} media, production & business services open for booking."
            )
        }

        // Featured Community & Production Spotlights
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Featured Spotlights",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(BrandCatalog.marketplaceSpotlights, key = { it.id }) { spot ->
                        Card(
                            modifier = Modifier.width(254.dp),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column {
                                Image(
                                    painter = painterResource(id = spot.imageResId),
                                    contentDescription = spot.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                )
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${spot.categoryLabel.uppercase()} • ${spot.location}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = spot.title, style = MaterialTheme.typography.titleSmall)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = spot.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        items(BrandCatalog.marketplaceOfferings, key = { it.id }) { offering ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    if (offering.imageResId != null) {
                        Image(
                            painter = painterResource(id = offering.imageResId),
                            contentDescription = offering.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = offering.turnaround,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = offering.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = offering.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = offering.priceNote,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedCategory = offering.category
                                    subject = offering.title
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Request in App")
                            }
                            Button(
                                onClick = {
                                    val url = BrandCatalog.buildWhatsAppUrl(
                                        "Hello Viki's Media House, I would like to enquire about: ${offering.title}."
                                    )
                                    openExternalUrl(context, url)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp")
                            }
                        }
                    }
                }
            }
        }

        // In-App Enquiry Form persisted to Firestore
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Submit Service Enquiry",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Saved securely to your account pending review by the Viki’s Media House desk.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(serviceCategories) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(category.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen,
                                    selectedLabelColor = WarmGold
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it.take(120) },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("marketplace_subject_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = contactPhone,
                        onValueChange = { contactPhone = it.take(32) },
                        label = { Text("WhatsApp / Phone (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it.take(1000) },
                        label = { Text("Project details or enquiry") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("marketplace_details_input")
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onSubmitEnquiry(
                                selectedCategory,
                                subject,
                                details,
                                contactPhone.ifBlank { null }
                            ) {
                                subject = ""
                                details = ""
                                contactPhone = ""
                            }
                        },
                        enabled = !isActionLoading && subject.trim().length >= 2 && details.trim().length >= 4,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_enquiry_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Enquiry")
                    }
                }
            }
        }

        if (enquiries.isNotEmpty()) {
            item {
                Text(
                    text = "Your Recent Enquiries (${enquiries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(enquiries.take(5), key = { it.id }) { enq ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${EnquiryCategory.fromRaw(enq.category).label.uppercase()} • PENDING REVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = enq.title, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = enq.details,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
