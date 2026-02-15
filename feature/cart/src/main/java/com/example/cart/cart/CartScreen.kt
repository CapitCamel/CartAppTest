package com.example.cart.cart

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.cart.R
import com.example.domain.model.CartItem
import com.example.ui.CartUiTokens
import com.example.ui.DeleteBackground
import com.example.ui.LoadingContent
import com.example.ui.StepperButton
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CartRoute(
    onBack: () -> Unit,
    vm: CartViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()

    CartScreen(
        state = state,
        onBack = onBack,
        onClearAll = vm::onClear,
        onPlus = vm::onPlus,
        onMinus = vm::onMinus,
        onRemove = vm::onRemove,
        onCheckout = { /* не требуется по ТЗ */ }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    state: CartUiState,
    onBack: () -> Unit,
    onClearAll: () -> Unit,
    onPlus: (Int) -> Unit,
    onMinus: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onCheckout: () -> Unit
) {
    val showCheckout = !state.isLoading && !state.isEmpty

    Scaffold(
        containerColor = if (state.isEmpty) CartUiTokens.EmptyBg else CartUiTokens.ScreenBg,
        bottomBar = {
            if (showCheckout) {
                CheckoutCard(
                    total = state.total,
                    enabled = state.items.isNotEmpty(),
                    onCheckout = onCheckout
                )
            }
        }
    ) { padding ->
        when {
            state.isLoading -> {
                LoadingContent(padding)
            }
            state.isEmpty -> {
                EmptyCartContent(onGoToCatalog = onBack)
            }
            else -> {
                val top = padding.calculateTopPadding()
                val bottom = padding.calculateBottomPadding()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = top + 10.dp,
                        bottom = bottom + 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        CartHeader(
                            totalCount = state.totalCount,
                            totalPrice = state.total,
                            onBack = onBack,
                            onClearAll = onClearAll
                        )
                    }
                    item {
                        SectionPill(title = stringResource(R.string.cart_section_goods, state.totalCount))
                    }

                    items(
                        items = state.items,
                        key = { it.product.id }
                    ) { item ->
                        CartSwipeItem(
                            item = item,
                            onPlus = { onPlus(item.product.id) },
                            onMinus = { onMinus(item.product.id) },
                            onRemove = { onRemove(item.product.id) }
                        )
                    }

                    item { Spacer(Modifier.height(CartUiTokens.BottomSpacer)) }
                }
            }

        }

    }
}

@Composable
private fun CartHeader(
    totalCount: Int,
    totalPrice: Long,
    onBack: () -> Unit,
    onClearAll: () -> Unit
) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CartUiTokens.SmallShape)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.cart_back)
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.cart_title),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = CartUiTokens.TitleColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "• $totalCount товаров • ${formatPriceRub(totalPrice)}",
                    fontSize = 16.sp,
                    color = CartUiTokens.SubTitleColor
                )
            }

            Spacer(Modifier.width(12.dp))

            ClearAllChip(onClick = onClearAll)
        }
    }
}

@Composable
private fun ClearAllChip(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = CartUiTokens.PillBg,
        shape = CartUiTokens.SmallShape
    ) {
        Text(
            text = stringResource(R.string.cart_clear_all),
            modifier = Modifier
                .height(40.dp)
                .padding(horizontal = 14.dp)
                .wrapContentHeight(Alignment.CenterVertically),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF4B4B4B)
        )
    }
}

@Composable
private fun SectionPill(title: String) {
    Surface(
        color = CartUiTokens.PillBg,
        shape = CartUiTokens.PillShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Box(contentAlignment = Alignment.CenterStart) {
            Text(
                text = title,
                modifier = Modifier.padding(horizontal = 18.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )
        }
    }
}

@Composable
private fun CartSwipeItem(
    item: CartItem,
    onPlus: () -> Unit,
    onMinus: () -> Unit,
    onRemove: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) {
                onRemove()
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            DeleteBackground()
        }
    ) {
        CartItemCard(
            item = item,
            onPlus = onPlus,
            onMinus = onMinus
        )
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onPlus: () -> Unit,
    onMinus: () -> Unit
) {
    Card(
        shape = CartUiTokens.CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF2F2F2)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = item.product.image,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text = item.product.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CartUiTokens.TextColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatPriceRub(item.product.price),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111111)
                )

                Spacer(Modifier.weight(1f))

                QtyControl(
                    qty = item.quantity,
                    onPlus = onPlus,
                    onMinus = onMinus
                )
            }
        }
    }
}

@Composable
private fun QtyControl(
    qty: Int,
    onPlus: () -> Unit,
    onMinus: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepperButton(text = "−", onClick = onMinus)

        Spacer(Modifier.width(8.dp))

        Surface(
            shape = CartUiTokens.SmallShape,
            color = Color.White,
            border = BorderStroke(1.dp, CartUiTokens.StepperBorder),
            modifier = Modifier.height(40.dp)
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 62.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.cart_qty_format, qty),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1A1A)
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        StepperButton(text = "+", onClick = onPlus)
    }
}

@Composable
private fun CheckoutCard(
    total: Long,
    enabled: Boolean,
    onCheckout: () -> Unit
) {
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CartUiTokens.CheckoutBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatPriceRub(total),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = CartUiTokens.CheckoutPrimary,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = onCheckout,
                    enabled = enabled,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CartUiTokens.CheckoutPrimary),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.cart_checkout),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCartContent(
    onGoToCatalog: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_empty_cart),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(44.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.cart_empty_title),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = CartUiTokens.EmptyText
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.cart_empty_desc),
                fontSize = 16.sp,
                color = CartUiTokens.EmptyText,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onGoToCatalog,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CartUiTokens.EmptyBtnBg),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.cart_empty_to_catalog),
                    color = CartUiTokens.EmptyBtnText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun formatPriceRub(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(Locale("ru", "RU"))
    return "${nf.format(amount)} ₽"
}