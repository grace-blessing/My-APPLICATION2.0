package com.grace.renthive.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.grace.renthive.model.Property
import com.grace.renthive.navigation.ROUTES
import com.grace.renthive.viewmodel.AuthViewModel
import com.grace.renthive.viewmodel.PropertyViewModel
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.yield
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    propertyViewModel: PropertyViewModel,
    authViewModel: AuthViewModel
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RentHive", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(ROUTES.AddProperty.route) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Property", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (propertyViewModel.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (propertyViewModel.filteredProperties.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No properties found", color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { propertyViewModel.seedSampleData() }) {
                            Text("Seed Sample Data")
                        }
                    }
                }
            } else {
                LazyColumn {
                    // Interior Carousel Header
                    item {
                        InteriorCarousel()
                    }
                    
                    item {
                        Text(
                            text = "Featured Properties",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    items(propertyViewModel.filteredProperties) { property ->
                        PropertyItem(
                            property = property,
                            onImageClick = {
                                navController.navigate(ROUTES.PropertyDetails.createRoute(property.id ?: ""))
                            },
                            onApplyClick = {
                                // Direct application logic or navigation
                                navController.navigate(ROUTES.PropertyDetails.createRoute(property.id ?: ""))
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = Color.LightGray.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InteriorCarousel() {
    val baseUrl = "https://kzrpycixlrvqsjcuhxwr.supabase.co/storage/v1/object/public/property-images"
    val interiorImages = listOf(
        "$baseUrl/sitting_room.jpg",
        "$baseUrl/kitchen.jpg",
        "$baseUrl/bedroom.jpg",
        "$baseUrl/bathroom.jpg"
    )
    
    val pagerState = rememberPagerState(pageCount = { interiorImages.size })

    // Automatic movement logic
    LaunchedEffect(Unit) {
        while (true) {
            yield()
            delay(3000) // Move every 3 seconds
            if (pagerState.pageCount > 0) {
                val nextPage = (pagerState.currentPage + 1) % pagerState.pageCount
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = "Interior",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
        ) { page ->
            AsyncImage(
                model = interiorImages[page],
                contentDescription = "Interior Visual",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun PropertyItem(
    property: Property,
    onImageClick: () -> Unit,
    onApplyClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Clickable Property Image (Apartment/Bedsitter etc)
        AsyncImage(
            model = property.image_url,
            contentDescription = "Property Image",
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onImageClick() },
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = property.title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1
            )
            Text(
                text = property.location_name,
                color = Color.Gray,
                fontSize = 14.sp
            )
            Text(
                text = "KSh ${String.format(Locale.getDefault(), "%,.0f", property.price)}/mo",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
            
            // Button to allow applying for the house
            Button(
                onClick = onApplyClick,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .height(36.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF003366))
            ) {
                Text("Apply Now", fontSize = 12.sp)
            }
        }
    }
}
