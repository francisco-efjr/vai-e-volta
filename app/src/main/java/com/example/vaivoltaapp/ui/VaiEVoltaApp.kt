package com.example.vaivoltaapp.ui

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.vaivoltaapp.designsystem.VvTheme
import com.example.vaivoltaapp.ui.auth.LoginRoute
import com.example.vaivoltaapp.ui.auth.RegisterRoute
import com.example.vaivoltaapp.ui.chat.ChatRoute
import com.example.vaivoltaapp.ui.home.HomeRoute
import com.example.vaivoltaapp.ui.item.EditItemRoute
import com.example.vaivoltaapp.ui.item.ItemDetailRoute
import com.example.vaivoltaapp.ui.loan.LoanDetailRoute
import com.example.vaivoltaapp.ui.loan.LoansRoute
import com.example.vaivoltaapp.ui.loan.RequestLoanRoute
import com.example.vaivoltaapp.ui.navigation.ChangePassword
import com.example.vaivoltaapp.ui.navigation.Chat
import com.example.vaivoltaapp.ui.navigation.EditItem
import com.example.vaivoltaapp.ui.navigation.EditProfile
import com.example.vaivoltaapp.ui.navigation.Favorites
import com.example.vaivoltaapp.ui.navigation.Home
import com.example.vaivoltaapp.ui.navigation.ItemDetail
import com.example.vaivoltaapp.ui.navigation.LoanDetail
import com.example.vaivoltaapp.ui.navigation.Loans
import com.example.vaivoltaapp.ui.navigation.Login
import com.example.vaivoltaapp.ui.navigation.MyItems
import com.example.vaivoltaapp.ui.navigation.Profile
import com.example.vaivoltaapp.ui.navigation.Register
import com.example.vaivoltaapp.ui.navigation.RequestLoan
import com.example.vaivoltaapp.ui.navigation.Route
import com.example.vaivoltaapp.ui.navigation.Search
import com.example.vaivoltaapp.ui.navigation.isTopLevel
import com.example.vaivoltaapp.ui.profile.ChangePasswordRoute
import com.example.vaivoltaapp.ui.profile.EditProfileRoute
import com.example.vaivoltaapp.ui.profile.FavoritesRoute
import com.example.vaivoltaapp.ui.profile.MyItemsRoute
import com.example.vaivoltaapp.ui.profile.ProfileRoute
import com.example.vaivoltaapp.ui.search.SearchRoute

@Composable
fun VaiEVoltaApp(viewModel: AppViewModel) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    when (session) {
        SessionState.Loading -> Unit // a splash do sistema continua na tela
        SessionState.SignedOut -> AuthNavigation()
        is SessionState.SignedIn -> {
            val pending by viewModel.pendingRequests.collectAsStateWithLifecycle()
            MainNavigation(pendingRequests = pending)
        }
    }
}

@Composable
private fun AuthNavigation() {
    val backStack = rememberNavBackStack(Login)
    AppNavDisplay(backStack) {
        entryProvider {
            entry<Login> { LoginRoute(onRegister = { backStack.add(Register) }) }
            entry<Register> { RegisterRoute(onBack = { backStack.removeLastOrNull() }) }
        }
    }
}

private data class Tab(val route: Route, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    Tab(Home, "Início", Icons.Outlined.Home, Icons.Filled.Home),
    Tab(Search(), "Buscar", Icons.Outlined.Search, Icons.Filled.Search),
    Tab(Loans, "Empréstimos", Icons.Outlined.SwapHoriz, Icons.Filled.SwapHoriz),
    Tab(Profile, "Perfil", Icons.Outlined.Person, Icons.Filled.Person),
)

@Composable
private fun MainNavigation(pendingRequests: Int) {
    val backStack = rememberNavBackStack(Home)
    val top = backStack.lastOrNull() as? Route ?: Home
    val navState = rememberNavigationSuiteScaffoldState()
    LaunchedEffect(top.isTopLevel) { if (top.isTopLevel) navState.show() else navState.hide() }

    fun go(route: Route) = backStack.add(route)
    fun back() { backStack.removeLastOrNull() }
    fun selectTab(route: Route) {
        if (top == route) return
        backStack.clear()
        backStack.add(Home)
        if (route != Home) backStack.add(route)
    }

    NavigationSuiteScaffold(
        state = navState,
        navigationSuiteItems = {
            tabs.forEach { tab ->
                val selected = top == tab.route
                item(
                    selected = selected,
                    onClick = { selectTab(tab.route) },
                    label = { Text(tab.label) },
                    icon = {
                        if (tab.route == Loans && pendingRequests > 0) {
                            BadgedBox(badge = {
                                Badge(androidx.compose.ui.Modifier.semantics { contentDescription = "$pendingRequests pedidos para responder" }) { Text("$pendingRequests") }
                            }) { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) }
                        } else {
                            Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null)
                        }
                    },
                )
            }
        },
    ) {
        AppNavDisplay(backStack) {
            entryProvider {
                entry<Home> {
                    HomeRoute(
                        onOpenItem = { go(ItemDetail(it)) },
                        onOpenCategory = { go(Search(it)) },
                        onSearch = { selectTab(Search()) },
                        onPublish = { go(EditItem()) },
                        onOpenLoans = { selectTab(Loans) },
                        onOpenLoan = { go(LoanDetail(it)) },
                    )
                }
                entry<Search> { key ->
                    SearchRoute(
                        categoryId = key.categoryId,
                        onOpenItem = { go(ItemDetail(it)) },
                        onBack = if (key.categoryId != null) ({ back() }) else null,
                    )
                }
                entry<Loans> { LoansRoute(onOpenLoan = { go(LoanDetail(it)) }, onExplore = { selectTab(Search()) }) }
                entry<Profile> {
                    ProfileRoute(
                        onMyItems = { go(MyItems) }, onFavorites = { go(Favorites) },
                        onEditProfile = { go(EditProfile) }, onChangePassword = { go(ChangePassword) },
                    )
                }
                entry<ItemDetail> { key ->
                    ItemDetailRoute(
                        itemId = key.itemId, onBack = ::back,
                        onRequest = { go(RequestLoan(key.itemId)) },
                        onOpenLoan = { go(LoanDetail(it)) },
                        onEdit = { go(EditItem(key.itemId)) },
                    )
                }
                entry<RequestLoan> { key ->
                    RequestLoanRoute(
                        itemId = key.itemId, onBack = ::back,
                        onRequested = { loanId -> back(); go(LoanDetail(loanId)) },
                    )
                }
                entry<LoanDetail> { key ->
                    LoanDetailRoute(
                        loanId = key.loanId, onBack = ::back,
                        onOpenItem = { go(ItemDetail(it)) }, onChat = { go(Chat(key.loanId)) },
                    )
                }
                entry<Chat> { key -> ChatRoute(loanId = key.loanId, onBack = ::back) }
                entry<EditItem> { key ->
                    EditItemRoute(
                        itemId = key.itemId, onBack = ::back,
                        onSaved = { id -> back(); if (key.itemId == null) go(ItemDetail(id)) },
                    )
                }
                entry<MyItems> { MyItemsRoute(onBack = ::back, onOpenItem = { go(ItemDetail(it)) }, onPublish = { go(EditItem()) }) }
                entry<Favorites> { FavoritesRoute(onBack = ::back, onOpenItem = { go(ItemDetail(it)) }) }
                entry<EditProfile> { EditProfileRoute(onBack = ::back) }
                entry<ChangePassword> { ChangePasswordRoute(onBack = ::back) }
            }
        }
    }
}

@Composable
private fun AppNavDisplay(backStack: NavBackStack<NavKey>, provider: () -> (NavKey) -> androidx.navigation3.runtime.NavEntry<NavKey>) {
    val motion = VvTheme.motion
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = {
            ContentTransform(
                slideInHorizontally(motion.smooth()) { it / 5 } + fadeIn(motion.smooth()),
                fadeOut(motion.snappy()),
            )
        },
        popTransitionSpec = {
            ContentTransform(fadeIn(motion.smooth()), slideOutHorizontally(motion.smooth()) { it / 5 } + fadeOut(motion.snappy()))
        },
        predictivePopTransitionSpec = {
            ContentTransform(fadeIn(motion.smooth()), slideOutHorizontally(motion.smooth()) { it / 5 } + fadeOut(motion.snappy()))
        },
        entryProvider = provider(),
    )
}
