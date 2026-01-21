package com.myjar.jarassignment.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.myjar.jarassignment.data.model.ComputerItem
import com.myjar.jarassignment.ui.vm.JarViewModel
import com.myjar.jarassignment.ui.vm.UiState

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: JarViewModel,
) {
    val navController = rememberNavController()


    NavHost(modifier = modifier, navController = navController, startDestination = "item_list") {
        composable("item_list") {
            ItemListScreen(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable("item_detail/{itemId}") { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId")
            ItemDetailScreen(itemId = itemId, viewModel = viewModel)
        }
    }
}

@Composable
fun ItemListScreen(
    viewModel: JarViewModel,
    navController: NavHostController
) {
    val uiState = viewModel.uiState.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
    SearchBar(
        onSearch = viewModel::onSearch
    )
    Spacer(modifier = Modifier.height(16.dp))

        when (val state = uiState.value) {
            is UiState.Loading -> {
                Text(text = "Loading...")
            }
            is UiState.Error -> {
                Text(text = "Error: ${state.message}",
                    color = Color.Red)
            }
            is UiState.Success -> {
                LazyColumn {
                    items(state.data) { item ->
                        ItemCard(item){
                            navController.navigate("item_detail/${item.id}")
                        }

                }
            }
        }
        }
    }
}

@Composable
fun ItemCard(item: ComputerItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() }
    ) {
        Text(text = item.name, fontWeight = FontWeight.Bold, color = Color.Black)
    }
}

@Composable
fun ItemDetailScreen(itemId: String?,viewModel: JarViewModel) {
    // Fetch the item details based on the itemId
    // Here, you can fetch it from the ViewModel or repository
    val item = viewModel.getItem(itemId ?: "")
    if (item == null){
        Text(text = "Item not found", modifier = Modifier.padding(16.dp))
        return
   }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text(text = item.name, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(12.dp))

        item.data?.let { data ->
            data.color?.let { Text(text = "Color: $it") }
            data.capacity?.let { Text(text = "Capacity: $it") }
            data.capacityGB?.let { Text(text = "Capacity: $it GB") }
            data.price?.let { Text(text = "Price: $it") }
            data.screenSize?.let { Text(text = "Screen Size: $it") }
            data.description?.let { Text(text = "Description: $it") }
            data.generation?.let { Text(text = "Generation: $it") }
            data.strapColour?.let { Text(text = "Strap Colour: $it") }
            data.caseSize?.let { Text(text = "Case Size: $it") }
            data.cpuModel?.let { Text(text = "CPU Model: $it") }
            data.hardDiskSize?.let { Text(text = "Hard Disk Size: $it") }
        } ?: Text(
                text = "No data available",
                modifier = Modifier.padding(16.dp)
            )
    }
//    Text(
//        text = "Item Details for ID: $itemId",
//
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp)
//    )
}

@Composable
fun SearchBar(onSearch: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    TextField(
        value = text,
        onValueChange = {
            text = it
            onSearch(it)
        },
        placeholder = {
            Text("Search items...")
        },
        modifier = Modifier.fillMaxWidth())
}